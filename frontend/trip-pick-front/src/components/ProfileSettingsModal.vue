<script setup lang="ts">
import { ref, watch, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useNotificationStore } from "@/stores/notification";
import Modal from "./Modal.vue";
import ConfirmModal from "./ConfirmModal.vue";
import { User, Camera, Lock, ChevronDown, ChevronUp, Trash2, Check } from "lucide-vue-next";
import { updateMyProfile, uploadFile, deleteMyAccount, changeMyPassword, checkNicknameAvailability } from "@/utils/api";

const props = defineProps({
  isOpen: {
    type: Boolean,
    required: true,
  },
});

const emit = defineEmits(["close", "profile-updated"]);

const userStore = useUserStore();
const notificationStore = useNotificationStore();
const router = useRouter();

const nickname = ref("");
const profileImage = ref("");
const selectedFile = ref<File | null>(null);
const previewUrl = ref("");

// 비밀번호 변경 관련 refs
const showPasswordChange = ref(false);
const currentPassword = ref("");
const newPassword = ref("");
const confirmPassword = ref("");

// 닉네임 중복 확인 상태
type Status = "idle" | "checking" | "available" | "taken";
const nicknameStatus = ref<Status>("idle");
const nicknameMessage = ref("");

// 모달이 열릴 때 데이터 동기화
watch(
  () => props.isOpen,
  async (newVal) => {
    if (newVal) {
      // 최신 정보 한 번 더 가져오기
      if (userStore.fetchUser) await userStore.fetchUser();
      
      nickname.value = userStore.currentUser?.nickname || "";
      profileImage.value = userStore.currentUser?.profileImage || "";
      selectedFile.value = null;
      previewUrl.value = userStore.currentUser?.profileImage || "";
      
      // 상태 초기화
      showPasswordChange.value = false;
      currentPassword.value = "";
      newPassword.value = "";
      confirmPassword.value = "";
      nicknameStatus.value = "idle";
      nicknameMessage.value = "";
    }
  }
);

let nicknameTimeout: any;
const handleNicknameInput = () => {
    nicknameStatus.value = "checking";
    nicknameMessage.value = "확인 중...";
    clearTimeout(nicknameTimeout);
    
    nicknameTimeout = setTimeout(async () => {
        if (!nickname.value?.trim()) {
            nicknameStatus.value = "taken";
            nicknameMessage.value = "닉네임을 입력해주세요.";
            return;
        }
        
        // 현재 본인의 닉네임과 같다면 체크 생략
        if (nickname.value === userStore.currentUser?.nickname) {
            nicknameStatus.value = "idle";
            nicknameMessage.value = "";
            return;
        }

        try {
            const response = await checkNicknameAvailability(nickname.value);
            if (response.ok) {
                nicknameStatus.value = "available";
                nicknameMessage.value = "사용 가능한 닉네임입니다.";
            } else {
                nicknameStatus.value = "taken";
                nicknameMessage.value = "이미 사용 중인 닉네임입니다.";
            }
        } catch {
            nicknameStatus.value = "idle";
            nicknameMessage.value = "확인 중 오류가 발생했습니다.";
        }
    }, 500);
};

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    selectedFile.value = file;
    previewUrl.value = URL.createObjectURL(file);
  }
};

const handleSave = async () => {
  try {
    let finalProfileImageUrl = profileImage.value;

    if (selectedFile.value) {
      notificationStore.show("업로드", "이미지를 업로드 중입니다...", "info");
      finalProfileImageUrl = await uploadFile(selectedFile.value);
    }

    await updateMyProfile({
      nickname: nickname.value,
      profileImage: finalProfileImageUrl,
    });

    notificationStore.show("성공", "프로필이 성공적으로 업데이트되었습니다.", "success");

    if (userStore.fetchUser) await userStore.fetchUser();
    emit("profile-updated");
    emit("close");
  } catch (error: any) {
    notificationStore.show("오류", error.message || "업데이트 실패", "error");
  }
};

const handleClose = () => { emit("close"); };

// 탈퇴 확인 모달 상태
const showDeleteConfirm = ref(false);
const handleDelete = () => { showDeleteConfirm.value = true; };
const confirmDelete = async () => {
  try {
    await deleteMyAccount();
    notificationStore.show("성공", "그동안 이용해주셔서 감사합니다.", "success");
    userStore.logout();
    showDeleteConfirm.value = false;
    emit("close");
    router.push("/");
  } catch (error: any) {
    notificationStore.show("오류", "탈퇴 처리 중 실패했습니다.", "error");
  }
};

const handleChangePassword = async () => {
  if (!currentPassword.value || !newPassword.value || !confirmPassword.value) {
    notificationStore.show("알림", "모든 필드를 입력해주세요.", "info");
    return;
  }
  if (newPassword.value !== confirmPassword.value) {
    notificationStore.show("오류", "새 비밀번호가 일치하지 않습니다.", "error");
    return;
  }
  
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!passwordRegex.test(newPassword.value)) {
    notificationStore.show("오류", "비밀번호 규칙을 확인해주세요.", "error");
    return;
  }

  try {
    await changeMyPassword({
      currentPassword: currentPassword.value,
      newPassword: newPassword.value,
    });
    notificationStore.show("성공", "비밀번호가 변경되었습니다. 다시 로그인해주세요!", "success");
    
    // 비밀번호 변경 시 보안상 로그아웃 처리하거나 모달 닫기
    userStore.logout();
    emit("close");
    router.push("/");
  } catch (error: any) {
    notificationStore.show("오류", "현재 비밀번호가 틀렸거나 변경에 실패했습니다.", "error");
  }
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <div class="p-2">
      <!-- Header -->
      <div class="text-center mb-10">
        <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">프로필 설정</h2>
        <p class="text-slate-500 text-sm font-medium">당신의 정보를 최신으로 유지하세요</p>
      </div>

      <!-- Avatar Edit -->
      <div class="flex flex-col items-center mb-10">
        <div class="relative group cursor-pointer">
          <div class="w-32 h-32 rounded-full border-4 border-slate-50 shadow-xl bg-slate-100 overflow-hidden">
            <img v-if="previewUrl" :src="previewUrl" class="w-full h-full object-cover transition-transform group-hover:scale-110" />
            <div v-else class="w-full h-full flex items-center justify-center text-slate-300"><User class="w-16 h-16" /></div>
          </div>
          <label for="fileInput" class="absolute inset-0 flex flex-col items-center justify-center bg-slate-900/40 opacity-0 group-hover:opacity-100 transition-opacity rounded-full cursor-pointer">
            <Camera class="w-8 h-8 text-white mb-1" />
            <span class="text-[10px] font-bold text-white uppercase tracking-widest">Change</span>
          </label>
          <input id="fileInput" type="file" accept="image/*" class="hidden" @change="handleFileChange" />
        </div>
      </div>

      <!-- Profile Form -->
      <form @submit.prevent="handleSave" class="space-y-6">
        <div class="space-y-2">
          <label for="nickname" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Nickname</label>
          <div class="relative">
            <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input id="nickname" type="text" v-model="nickname" @input="handleNicknameInput" class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-bold text-slate-900 shadow-inner" required />
          </div>
          <div v-if="nicknameMessage" class="text-[11px] font-bold ml-1" :class="{'text-blue-600': nicknameStatus === 'available', 'text-red-500': nicknameStatus === 'taken'}">{{ nicknameMessage }}</div>
        </div>

        <div class="flex gap-3 pt-4">
          <button type="button" @click="handleClose" class="flex-1 py-4 bg-slate-100 text-slate-600 rounded-2xl hover:bg-slate-200 transition-all font-bold text-sm">취소</button>
          <button type="submit" :disabled="nicknameStatus === 'taken' || nicknameStatus === 'checking'" class="flex-1 py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-sm shadow-xl shadow-slate-200 disabled:opacity-50">설정 저장</button>
        </div>
      </form>

      <!-- Password Change Section -->
      <div class="mt-8 pt-8 border-t border-slate-50">
        <button @click="showPasswordChange = !showPasswordChange" class="flex items-center justify-between w-full px-5 py-4 bg-slate-50 hover:bg-slate-100 rounded-2xl transition-all group">
          <div class="flex items-center gap-3">
            <Lock class="w-4 h-4 text-slate-400 group-hover:text-blue-600 transition-colors" />
            <span class="text-sm font-bold text-slate-700">비밀번호 변경</span>
          </div>
          <component :is="showPasswordChange ? ChevronUp : ChevronDown" class="w-4 h-4 text-slate-400" />
        </button>

        <transition name="slide">
          <div v-if="showPasswordChange" class="mt-4 p-6 bg-white rounded-3xl border border-slate-100 shadow-sm space-y-5 animate-in fade-in slide-in-from-top-4 duration-300">
            <div class="space-y-1.5">
              <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Current Password</label>
              <input type="password" v-model="currentPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all text-slate-900 font-bold shadow-inner" placeholder="현재 비밀번호" />
            </div>
            <div class="space-y-1.5">
              <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">New Password</label>
              <input type="password" v-model="newPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all text-slate-900 font-bold shadow-inner" placeholder="새 비밀번호 (8자 이상, 영문+특수문자)" />
            </div>
            <div class="space-y-1.5">
              <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Confirm New Password</label>
              <input type="password" v-model="confirmPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all text-slate-900 font-bold shadow-inner" placeholder="새 비밀번호 확인" />
              <div v-if="confirmPassword" class="text-[11px] font-bold ml-1 mt-1">
                <span v-if="newPassword === confirmPassword" class="text-blue-600">새 비밀번호가 일치합니다.</span>
                <span v-else class="text-red-500">새 비밀번호가 일치하지 않습니다.</span>
              </div>
            </div>
            <button @click="handleChangePassword" class="w-full py-4 bg-blue-600 text-white rounded-2xl font-black text-sm hover:bg-blue-700 shadow-lg shadow-blue-100 transition-all active:scale-[0.98]">비밀번호 업데이트</button>
          </div>
        </transition>
      </div>

      <!-- Danger Zone -->
      <div class="mt-10 flex justify-center">
        <button @click="handleDelete" class="flex items-center gap-1.5 text-[10px] font-black text-slate-300 hover:text-red-500 transition-colors uppercase tracking-widest">
          <Trash2 class="w-3 h-3" /> 계정 삭제하기
        </button>
      </div>
    </div>

    <!-- Confirm Modal -->
    <ConfirmModal :isOpen="showDeleteConfirm" title="회원 탈퇴" message="정말로 TripPick을 떠나시겠습니까? 작성하신 모든 계획과 정보가 삭제되며 복구할 수 없습니다." type="danger" @close="showDeleteConfirm = false" @confirm="confirmDelete" />
  </Modal>
</template>

<style scoped>
.slide-enter-active, .slide-leave-active { transition: all 0.3s ease-out; }
.slide-enter-from, .slide-leave-to { opacity: 0; transform: translateY(-10px); }
</style>
