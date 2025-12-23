<script setup lang="ts">
import { ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useNotificationStore } from "@/stores/notification";
import Modal from "./Modal.vue";
import { User, Upload } from "lucide-vue-next";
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
      // 모달 열릴 때 비밀번호 및 닉네임 확인 필드 초기화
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
    nicknameMessage.value = "닉네임 중복 확인 중...";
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

// 파일 선택 핸들러 추가
const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    selectedFile.value = file;
    // 브라우저 내 미리보기 생성
    previewUrl.value = URL.createObjectURL(file);
  }
};
const handleSave = async () => {
  try {
    let finalProfileImageUrl = profileImage.value;

    // 1. 선택된 파일이 있으면 먼저 업로드 진행
    if (selectedFile.value) {
      notificationStore.show("정보", "이미지를 업로드 중입니다...");
      finalProfileImageUrl = await uploadFile(selectedFile.value);
    }

    // 2. 업로드된 URL(또는 기존 URL)과 함께 프로필 업데이트
    await updateMyProfile({
      nickname: nickname.value,
      profileImage: finalProfileImageUrl,
    });

    notificationStore.show("성공", "프로필이 성공적으로 업데이트되었습니다.");

    // 유저 정보 갱신 (이미지 포함)
    if (userStore.fetchUser) {
      await userStore.fetchUser();
    }

    emit("profile-updated");
    emit("close");
  } catch (error: any) {
    console.error("Failed to update profile:", error);
    notificationStore.show(
      "오류",
      error.message || "프로필 업데이트에 실패했습니다."
    );
  }
};

const handleClose = () => {
  emit("close");
};

const handleDelete = async () => {
  const confirmed = confirm(
    "정말로 회원 탈퇴를 하시겠습니까? 이 작업은 되돌릴 수 없습니다."
  );
  if (confirmed) {
    try {
      await deleteMyAccount();
      notificationStore.show("성공", "회원 탈퇴가 완료되었습니다. 이용해주셔서 감사합니다.");
      userStore.logout();
      emit("close");
      router.push("/");
    } catch (error: any) {
      console.error("Failed to delete account:", error);
      notificationStore.show(
        "오류",
        error.message || "회원 탈퇴에 실패했습니다."
      );
    }
  }
};

const handleChangePassword = async () => {
  if (newPassword.value !== confirmPassword.value) {
    notificationStore.show("오류", "새 비밀번호가 일치하지 않습니다.");
    return;
  }
   if (!newPassword.value || !currentPassword.value) {
    notificationStore.show("오류", "모든 비밀번호 필드를 입력해주세요.");
    return;
  }
  
  const passwordRegex =
    /^(?=.*[A-Za-z])(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!passwordRegex.test(newPassword.value)) {
    notificationStore.show("오류", "새 비밀번호는 8자 이상이며, 영어와 특수문자를 포함해야 합니다.");
    return;
  }

  try {
    await changeMyPassword({
      currentPassword: currentPassword.value,
      newPassword: newPassword.value,
    });
    notificationStore.show("성공", "비밀번호가 성공적으로 변경되었습니다.");
    // 필드 초기화 및 폼 숨기기
    currentPassword.value = "";
    newPassword.value = "";
    confirmPassword.value = "";
    showPasswordChange.value = false;
  } catch (error: any) {
    console.error("Failed to change password:", error);
    notificationStore.show("오류", error.message || "비밀번호 변경에 실패했습니다.");
  }
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <div class="text-center mb-6">
      <h2
        class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
      >
        프로필 설정
      </h2>
      <p class="text-gray-500 mt-2">
        닉네임과 프로필 이미지를 변경할 수 있습니다.
      </p>
    </div>

    <form @submit.prevent="handleSave" class="space-y-4">
      <div class="space-y-2">
        <label for="nickname" class="text-sm font-medium text-gray-700"
          >닉네임</label
        >
        <div class="relative">
          <User
            class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
          />
          <input
            id="nickname"
            type="text"
            placeholder="새 닉네임을 입력하세요"
            v-model="nickname"
            @input="handleNicknameInput"
            class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
            required
          />
        </div>
        <div v-if="nicknameMessage" class="text-xs mt-1" :class="{'text-green-600': nicknameStatus === 'available', 'text-red-600': nicknameStatus === 'taken'}">{{ nicknameMessage }}</div>
      </div>

      <div class="space-y-2">
        <label class="text-sm font-medium text-gray-700">프로필 이미지</label>
        <div
          class="flex flex-col items-center gap-4 p-4 border-2 border-dashed border-gray-200 rounded-lg"
        >
          <!-- 미리보기 이미지 -->
          <div
            class="w-24 h-24 rounded-full overflow-hidden bg-gray-100 border-2 border-purple-100 shadow-sm"
          >
            <img
              v-if="previewUrl"
              :src="previewUrl"
              class="w-full h-full object-cover"
            />
            <div
              v-else
              class="w-full h-full flex items-center justify-center text-gray-400"
            >
              <User class="w-12 h-12" />
            </div>
          </div>

          <!-- 파일 선택 버튼 -->
          <label
            for="fileInput"
            class="flex items-center gap-2 px-4 py-2 bg-white border border-gray-300 rounded-md text-sm font-mediu text-gray-700 hover:bg-gray-50 cursor-pointer shadow-sm transition-all"
          >
            <Upload class="w-4 h-4 text-purple-600" />
            사진 변경하기
          </label>
          <input
            id="fileInput"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleFileChange"
          />
          <p class="text-xs text-gray-400">JPG, PNG 파일만 가능합니다.</p>
        </div>
      </div>

      <div class="pt-6 flex flex-col gap-3">
        <div class="flex gap-3">
          <button
            type="button"
            @click="handleClose"
            class="w-full py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition-all font-semibold"
          >
            취소
          </button>
          <button
            type="submit"
            :disabled="nicknameStatus === 'taken' || nicknameStatus === 'checking'"
            class="w-full py-2.5 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-lg hover:from-blue-600 hover:to-purple-700 transition-all font-semibold shadow-md hover:shadow-lg disabled:opacity-50"
          >
            저장
          </button>
        </div>
      </div>
    </form>

      <div class="space-y-4 pt-4">
        <button v-if="!showPasswordChange" @click="showPasswordChange = true" type="button" class="w-full py-2.5 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-all font-semibold">
          비밀번호 변경하기
        </button>
        <div v-else class="space-y-4 p-4 border rounded-lg bg-gray-50">
           <h3 class="text-lg font-bold text-center text-gray-800 mb-4">비밀번호 변경</h3>
           <div class="space-y-2">
              <label for="current-password" class="text-sm font-medium text-gray-700">현재 비밀번호</label>
              <input id="current-password" type="password" v-model="currentPassword" class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500" required />
           </div>
           <div class="space-y-2">
              <label for="new-password" class="text-sm font-medium text-gray-700">새 비밀번호</label>
              <input id="new-password" type="password" v-model="newPassword" class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500" required />
           </div>
           <div class="space-y-2">
              <label for="confirm-password" class="text-sm font-medium text-gray-700">새 비밀번호 확인</label>
              <input id="confirm-password" type="password" v-model="confirmPassword" class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500" required />
           </div>
           <div class="flex gap-2 pt-2">
             <button @click="showPasswordChange = false" type="button" class="w-full py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition-all font-medium">
                취소
             </button>
             <button @click="handleChangePassword" type="button" class="w-full py-2.5 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-all font-medium">
                비밀번호 변경
             </button>
           </div>
        </div>
      </div>

      <div class="relative py-4">
        <div class="absolute inset-0 flex items-center">
          <div class="w-full border-t border-gray-200"></div>
        </div>
        <div class="relative flex justify-center text-xs">
          <span class="bg-white px-2 text-gray-400">또는</span>
        </div>
      </div>
      <button
        type="button"
        @click="handleDelete"
        class="w-full py-2.5 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-all font-semibold"
      >
        회원 탈퇴
      </button>
  </Modal>
</template>
