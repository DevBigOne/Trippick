<script setup lang="ts">
import { ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useNotificationStore } from "@/stores/notification";
import Modal from "./Modal.vue";
import { User, Upload, Camera, Lock, ChevronDown, ChevronUp, Trash2 } from "lucide-vue-next";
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


// Watch for the modal opening and pre-fill the form with current user data
watch(
  () => props.isOpen,
  (newVal) => {
    if (newVal) {
      nickname.value = userStore.currentUser?.nickname || "";
      profileImage.value = userStore.currentUser?.profileImage || "";
      selectedFile.value = null;
      previewUrl.value = userStore.currentUser?.profileImage || "";
      showPasswordChange.value = false;
      currentPassword.value = "";
      newPassword.value = "";
      confirmPassword.value = "";
      nicknameStatus.value = "idle";
      nicknameMessage.value = "";
    }
  }
);

let nicknameTimeout: number;
const handleNicknameInput = () => {
    nicknameStatus.value = "checking";
    nicknameMessage.value = "아이디 확인 중...";
    clearTimeout(nicknameTimeout);
    nicknameTimeout = setTimeout(async () => {
        if (!nickname.value) {
            nicknameStatus.value = "taken";
            nicknameMessage.value = "닉네임을 입력해주세요.";
            return;
        }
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

    if (userStore.fetchUser) {
      await userStore.fetchUser();
    }

    emit("profile-updated");
    emit("close");
  } catch (error: any) {
    console.error("Failed to update profile:", error);
    notificationStore.show("오류", error.message || "프로필 업데이트에 실패했습니다.", "error");
  }
};

const handleClose = () => {
  emit("close");
};

const handleDelete = async () => {
  // 실제 ConfirmModal을 쓰고 싶지만 여기서는 로직 단순화를 위해 브라우저 confirm 유지 혹은 
  // 상위에서 처리하도록 유도. 일단 브라우저 confirm 대신 직접 모달 UI를 짤 수도 있음.
  if (confirm("정말로 회원 탈퇴를 하시겠습니까? 이 작업은 되돌릴 수 없습니다.")) {
    try {
      await deleteMyAccount();
      notificationStore.show("성공", "회원 탈퇴가 완료되었습니다.", "success");
      userStore.logout();
      emit("close");
      router.push("/");
    } catch (error: any) {
      notificationStore.show("오류", "회원 탈퇴에 실패했습니다.", "error");
    }
  }
};

const handleChangePassword = async () => {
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
    notificationStore.show("성공", "비밀번호가 변경되었습니다.", "success");
    currentPassword.value = "";
    newPassword.value = "";
    confirmPassword.value = "";
    showPasswordChange.value = false;
  } catch (error: any) {
    notificationStore.show("오류", error.message || "비밀번호 변경 실패", "error");
  }
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <!-- Header -->
    <div class="text-center mb-10">
      <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">
        프로필 설정
      </h2>
      <p class="text-slate-500 text-sm font-medium">프로필 정보를 관리하세요</p>
    </div>

    <!-- Avatar Edit -->
    <div class="flex flex-col items-center mb-10">
      <div class="relative group cursor-pointer">
        <div class="w-32 h-32 rounded-full border-4 border-slate-50 shadow-xl bg-slate-100 overflow-hidden">
          <img v-if="previewUrl" :src="previewUrl" class="w-full h-full object-cover transition-transform group-hover:scale-110" />
          <div
            v-else
            class="w-full h-full flex items-center justify-center text-slate-300"
          >
            <User class="w-16 h-16" />
          </div>
        </div>
        
        <!-- Overlay -->
        <label for="fileInput" class="absolute inset-0 flex flex-col items-center justify-center bg-slate-900/40 opacity-0 group-hover:opacity-100 transition-opacity rounded-full cursor-pointer">
          <Camera class="w-8 h-8 text-white mb-1" />
          <span class="text-[10px] font-bold text-white uppercase tracking-widest">Change</span>
        </label>
        <input id="fileInput" type="file" accept="image/*" class="hidden" @change="handleFileChange" />
      </div>
      <p class="mt-4 text-xs font-bold text-slate-400 uppercase tracking-tighter">Profile Picture</p>
    </div>

    <!-- Profile Form -->
    <form @submit.prevent="handleSave" class="space-y-6">
      <div class="space-y-2">
        <label for="nickname" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Nickname</label>
        <div class="relative">
          <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            id="nickname"
            type="text"
            v-model="nickname"
            @input="handleNicknameInput"
            class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 transition-all font-bold text-slate-900"
            required
          />
        </div>
        <div v-if="nicknameMessage" class="text-[11px] font-bold ml-1" :class="{'text-blue-600': nicknameStatus === 'available', 'text-red-500': nicknameStatus === 'taken'}">{{ nicknameMessage }}</div>
      </div>

      <!-- Action Buttons -->
      <div class="flex gap-3 pt-4">
        <button
          type="button"
          @click="handleClose"
          class="flex-1 py-4 bg-slate-100 text-slate-600 rounded-2xl hover:bg-slate-200 transition-all font-bold text-sm"
        >
          취소
        </button>
        <button
          type="submit"
          :disabled="nicknameStatus === 'taken' || nicknameStatus === 'checking'"
          class="flex-1 py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-sm shadow-xl shadow-slate-200 disabled:opacity-50"
        >
          설정 저장
        </button>
      </div>
    </form>

    <!-- Password Change Section -->
    <div class="mt-8 pt-8 border-t border-slate-50">
      <button 
        @click="showPasswordChange = !showPasswordChange" 
        class="flex items-center justify-between w-full px-4 py-3 bg-slate-50 hover:bg-slate-100 rounded-xl transition-all"
      >
        <div class="flex items-center gap-2">
          <Lock class="w-4 h-4 text-slate-400" />
          <span class="text-sm font-bold text-slate-700">비밀번호 변경</span>
        </div>
        <component :is="showPasswordChange ? ChevronUp : ChevronDown" class="w-4 h-4 text-slate-400" />
      </button>

      <transition
        enter-active-class="transition duration-300 ease-out"
        enter-from-class="transform -translate-y-4 opacity-0"
        enter-to-class="transform translate-y-0 opacity-100"
        leave-active-class="transition duration-200 ease-in"
        leave-from-class="transform translate-y-0 opacity-100"
        leave-to-class="transform -translate-y-4 opacity-0"
      >
        <div v-if="showPasswordChange" class="mt-4 p-6 bg-white rounded-2xl border border-slate-100 shadow-sm space-y-4">
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Current Password</label>
            <input type="password" v-model="currentPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all" />
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">New Password</label>
            <input type="password" v-model="newPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all" />
            <p class="text-[11px] font-medium text-slate-400 ml-1 mt-1">
              8자 이상, 영어와 특수문자를 포함해야 합니다.
            </p>
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Confirm New Password</label>
            <input type="password" v-model="confirmPassword" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all" />
            <!-- 실시간 일치 확인 메시지 -->
            <div v-if="confirmPassword" class="text-[11px] font-bold ml-1 mt-1">
              <span v-if="newPassword === confirmPassword" class="text-blue-600">새 비밀번호가 일치합니다.</span>
              <span v-else class="text-red-500">새 비밀번호가 일치하지 않습니다.</span>
            </div>
          </div>
          <button @click="handleChangePassword" class="w-full py-3.5 bg-blue-600 text-white rounded-xl font-bold text-sm hover:bg-blue-700 shadow-lg shadow-blue-100 transition-all mt-2">
            비밀번호 업데이트
          </button>
        </div>
      </transition>
    </div>

    <!-- Danger Zone -->
    <div class="mt-8 flex justify-center">
      <button
        @click="handleDelete"
        class="flex items-center gap-1.5 text-xs font-bold text-slate-300 hover:text-red-500 transition-colors"
      >
        <Trash2 class="w-3.5 h-3.5" />
        계정 삭제하기
      </button>
    </div>
  </Modal>
</template>