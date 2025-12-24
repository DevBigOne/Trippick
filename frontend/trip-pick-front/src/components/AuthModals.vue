<script setup lang="ts">
import { ref } from "vue";
import { Mail, Lock, User, Eye, EyeOff } from "lucide-vue-next";
import Modal from "./Modal.vue";
import { useUserStore } from "../stores/user";
import { useNotificationStore } from "../stores/notification";
import {
  signupUser,
  loginUser,
  resetPassword,
  sendVerificationCode,
  sendVerificationCodeForFindId,
  verifyCodeAndFindId,
  verifyEmail,
  checkUsernameAvailability,
  checkNicknameAvailability,
  type UserSignUpDto,
  type UserLoginDto,
  type ResetPasswordRequestDto,
  type EmailVerificationRequestDto,
} from "../utils/api";

defineProps({
  isOpen: {
    type: Boolean,
    required: true,
  },
});

const emit = defineEmits({
  close: null,
  loginSuccess: (username: string) => typeof username === 'string',
});

const userStore = useUserStore();
const notificationStore = useNotificationStore();

type ModalType = "login" | "signup" | "findId" | "findPassword";
const currentModal = ref<ModalType>("login");
const showPassword = ref(false);
const isLoading = ref(false);

// Login form
const loginUsername = ref("");
const loginPassword = ref("");

// Signup form
const signupId = ref("");
const signupUsername = ref("");
const signupEmail = ref("");
const signupPassword = ref("");
const signupPasswordConfirm = ref("");
const verificationCode = ref("");
const isEmailVerified = ref(false);
const emailSent = ref(false);

// 중복 확인 상태
type Status = "idle" | "checking" | "available" | "taken";
const usernameStatus = ref<Status>("idle");
const nicknameStatus = ref<Status>("idle");
const usernameMessage = ref("");
const nicknameMessage = ref("");


// Find ID form
const findIdEmail = ref("");
const foundId = ref("");
const findIdVerificationCode = ref("");
const findIdEmailSent = ref(false);

// Find Password form
const findPwEmail = ref("");
const findPwId = ref("");
const resetSuccess = ref(false);

let usernameTimeout: number;
const handleUsernameInput = () => {
  usernameStatus.value = "checking";
  usernameMessage.value = "아이디 중복 확인 중...";
  clearTimeout(usernameTimeout);
  usernameTimeout = setTimeout(async () => {
    if (!signupId.value) {
      usernameStatus.value = "idle";
      usernameMessage.value = "";
      return;
    }
    try {
      const response = await checkUsernameAvailability(signupId.value);
      if (response.ok) {
        usernameStatus.value = "available";
        usernameMessage.value = "사용 가능한 아이디입니다.";
      } else {
        usernameStatus.value = "taken";
        usernameMessage.value = "이미 사용 중인 아이디입니다.";
      }
    } catch {
      usernameStatus.value = "idle";
      usernameMessage.value = "확인 중 오류가 발생했습니다.";
    }
  }, 500);
};

let nicknameTimeout: number;
const handleNicknameInput = () => {
  nicknameStatus.value = "checking";
  nicknameMessage.value = "닉네임 중복 확인 중...";
  clearTimeout(nicknameTimeout);
  nicknameTimeout = setTimeout(async () => {
    if (!signupUsername.value) {
      nicknameStatus.value = "idle";
      nicknameMessage.value = "";
      return;
    }
    try {
      const response = await checkNicknameAvailability(signupUsername.value);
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


const handleLogin = async () => {
  const loginData: UserLoginDto = {
    username: loginUsername.value,
    password: loginPassword.value,
  };

  try {
    const response = await loginUser(loginData);
    userStore.login(response.accessToken);

    if (userStore.currentUser) {
      if (userStore.isAdmin) {
        notificationStore.show("로그인 성공", "관리자님 로그인하셨습니다.", "success");
      } else {
        notificationStore.show("로그인 성공", `${userStore.currentUser.nickname}님 환영합니다!`, "success");
      }
      emit("loginSuccess", userStore.currentUser.nickname);
      handleClose();
    } else {
       throw new Error("로그인 후 사용자 정보를 가져오는데 실패했습니다.");
    }

  } catch (error: any) {
    console.error("Login failed:", error);
    notificationStore.show("로그인 실패", error.message || "로그인 중 오류가 발생했습니다.");
  }
};

const handleSignup = async () => {
  if (!isEmailVerified.value) {
    notificationStore.show("이메일 인증 필요", "이메일 인증을 완료해주세요.");
    return;
  }

  if (signupPassword.value !== signupPasswordConfirm.value) {
    notificationStore.show("오류", "비밀번호가 일치하지 않습니다.");
    return;
  }

  const passwordRegex =
    /^(?=.*[A-Za-z])(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!passwordRegex.test(signupPassword.value)) {
    notificationStore.show("오류", "비밀번호는 8자 이상이며, 영어와 특수문자를 포함해야 합니다.");
    return;
  }

  const signupData: UserSignUpDto = {
    username: signupId.value,
    nickname: signupUsername.value,
    email: signupEmail.value,
    password: signupPassword.value,
  };
  isLoading.value = true;
  try {
    const successMessage = await signupUser(signupData);
    notificationStore.show("회원가입 성공", successMessage || "회원가입이 완료되었습니다!");
    currentModal.value = "login";
    resetForms();
  } catch (error: any) {
    console.error("Signup failed:", error);
    notificationStore.show("회원가입 실패", error.message || "회원가입 중 오류가 발생했습니다.");
  } finally {
    isLoading.value = false;
  }
};

const handleFindIdSendCode = async () => {
  if (!findIdEmail.value) {
    notificationStore.show("알림", "이메일을 입력해주세요.");
    return;
  }
  isLoading.value = true;
  try {
    const message = await sendVerificationCodeForFindId(findIdEmail.value);
    notificationStore.show("성공", message);
    findIdEmailSent.value = true;
  } catch (error: any) {
    notificationStore.show("인증 코드 전송 실패", error.message || "인증 코드 전송에 실패했습니다.");
  } finally {
    isLoading.value = false;
  }
};

const handleFindId = async () => {
  if (!findIdVerificationCode.value) {
    notificationStore.show("알림", "인증 코드를 입력해주세요.");
    return;
  }
  isLoading.value = true;
  try {
    const verificationData: EmailVerificationRequestDto = {
      email: findIdEmail.value,
      code: findIdVerificationCode.value,
    };
    const response = await verifyCodeAndFindId(verificationData);
    foundId.value = response.username;
  } catch (error: any) {
    console.error("Find ID failed:", error);
    notificationStore.show("아이디 찾기 실패", error.message || "아이디 찾기 중 오류가 발생했습니다.");
  } finally {
    isLoading.value = false;
  }
};

const handleFindPassword = async () => {
  const resetData: ResetPasswordRequestDto = {
    username: findPwId.value,
    email: findPwEmail.value,
  };

  if (!resetData.username || !resetData.email) {
    notificationStore.show("알림", "아이디와 이메일을 모두 입력해주세요.");
    return;
  }

  try {
    await resetPassword(resetData);
    notificationStore.show("성공", "임시 비밀번호가 이메일로 발송되었습니다. 확인 후 로그인해주세요.");
    resetSuccess.value = true;
    setTimeout(() => {
      currentModal.value = "login";
      resetSuccess.value = false;
      resetForms();
    }, 2000);
  } catch (error: any) {
    console.error("Find Password failed:", error);
    notificationStore.show("비밀번호 찾기 실패", error.message || "비밀번호 찾기 중 오류가 발생했습니다.");
  }
};

const handleSendVerificationCode = async () => {
  if (!signupEmail.value) {
    notificationStore.show("알림", "이메일을 입력해주세요.");
    return;
  }
  isLoading.value = true;
  try {
    const message = await sendVerificationCode(signupEmail.value);
    notificationStore.show("성공", message);
    emailSent.value = true;
  } catch (error: any) {
    notificationStore.show("인증 코드 전송 실패", error.message || "인증 코드 전송에 실패했습니다.");
  } finally {
    isLoading.value = false;
  }
};

const handleVerifyCode = async () => {
  if (!verificationCode.value) {
    notificationStore.show("알림", "인증 코드를 입력해주세요.");
    return;
  }
  const verificationData: EmailVerificationRequestDto = {
    email: signupEmail.value,
    code: verificationCode.value,
  };
  isLoading.value = true;
  try {
    const message = await verifyEmail(verificationData);
    notificationStore.show("성공", message);
    isEmailVerified.value = true;
  } catch (error: any) {
    notificationStore.show("인증 실패", error.message || "인증 코드 확인에 실패했습니다.");
  } finally {
    isLoading.value = false;
  }
};

const resetForms = () => {
  loginUsername.value = "";
  loginPassword.value = "";
  signupId.value = "";
  signupEmail.value = "";
  signupPassword.value = "";
  signupPasswordConfirm.value = "";
  signupUsername.value = "";
  findIdEmail.value = "";
  foundId.value = "";
  findIdEmailSent.value = false;
  findIdVerificationCode.value = "";
  findPwEmail.value = "";
  findPwId.value = "";
  showPassword.value = false;
  isEmailVerified.value = false;
  emailSent.value = false;
  verificationCode.value = "";
  usernameStatus.value = "idle";
  usernameMessage.value = "";
  nicknameStatus.value = "idle";
  nicknameMessage.value = "";
};

const handleClose = () => {
  resetForms();
  currentModal.value = "login";
  emit("close");
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <!-- Login Modal -->
    <div v-if="currentModal === 'login'">
      <div class="text-center mb-10">
        <h2
          class="text-3xl font-black tracking-tighter text-slate-900"
        >
          TripPick
        </h2>
        <p class="text-slate-500 mt-2 font-medium">프리미엄 여행의 시작, 로그인</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-5">
        <div class="space-y-2">
          <label for="login-username" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1"
            >ID</label
          >
          <div class="relative">
            <User
              class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400"
            />
            <input
              id="login-username"
              type="text"
              placeholder="아이디를 입력하세요"
              v-model="loginUsername"
              class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white focus:border-blue-500 transition-all font-medium text-slate-900"
              required
            />
          </div>
        </div>

        <div class="space-y-2">
          <label for="password" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1"
            >Password</label
          >
          <div class="relative">
            <Lock
              class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400"
            />
            <input
              id="password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="비밀번호를 입력하세요"
              v-model="loginPassword"
              class="w-full pl-12 pr-12 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white focus:border-blue-500 transition-all font-medium text-slate-900"
              required
            />
            <button
              type="button"
              @click="showPassword = !showPassword"
              class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 transition-colors"
            >
              <component :is="showPassword ? EyeOff : Eye" class="w-4 h-4" />
            </button>
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl shadow-slate-200 mt-4"
        >
          로그인
        </button>

        <div class="flex justify-between px-1">
          <button
            type="button"
            @click="currentModal = 'findId'"
            class="text-xs font-bold text-slate-400 hover:text-slate-900 transition-colors uppercase tracking-tighter"
          >
            아이디 찾기
          </button>
          <button
            type="button"
            @click="currentModal = 'findPassword'"
            class="text-xs font-bold text-slate-400 hover:text-slate-900 transition-colors uppercase tracking-tighter"
          >
            비밀번호 찾기
          </button>
        </div>

        <div class="text-center pt-8 border-t border-slate-50 mt-6">
          <span class="text-slate-400 text-sm font-medium">아직 회원이 아니신가요? </span>
          <button
            type="button"
            @click="currentModal = 'signup'"
            class="text-blue-600 hover:text-blue-700 text-sm font-bold ml-1 transition-colors"
          >
            회원가입
          </button>
        </div>
      </form>
    </div>

    <!-- Signup Modal -->
    <div v-if="currentModal === 'signup'" class="relative">
       <!-- Loading Overlay -->
        <div v-if="isLoading" class="absolute inset-0 bg-white/80 backdrop-blur-sm flex justify-center items-center z-10 rounded-2xl">
            <div class="flex flex-col items-center">
                <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-slate-900"></div>
                <p class="mt-4 text-slate-900 font-bold">처리 중입니다...</p>
            </div>
        </div>
      <div class="text-center mb-8">
        <h2
          class="text-3xl font-black tracking-tighter text-slate-900"
        >
          TripPick
        </h2>
        <p class="text-slate-500 mt-2 font-medium">새로운 프리미엄 여행의 시작</p>
      </div>

      <form @submit.prevent="handleSignup" class="space-y-4">
        <!-- ID -->
        <div class="space-y-1.5">
          <label for="signup-id" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">ID</label>
          <div class="relative">
            <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="signup-id"
              type="text"
              placeholder="아이디를 입력하세요"
              v-model="signupId"
              @input="handleUsernameInput"
              class="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium"
              required
            />
          </div>
          <div v-if="usernameMessage" class="text-[11px] font-bold ml-1" :class="{'text-blue-600': usernameStatus === 'available', 'text-red-500': usernameStatus === 'taken'}">{{ usernameMessage }}</div>
        </div>

        <!-- Nickname -->
        <div class="space-y-1.5">
          <label for="signup-username" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">Nickname</label>
          <div class="relative">
            <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="signup-username"
              type="text"
              placeholder="닉네임을 입력하세요"
              v-model="signupUsername"
              @input="handleNicknameInput"
              class="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium"
              required
            />
          </div>
           <div v-if="nicknameMessage" class="text-[11px] font-bold ml-1" :class="{'text-blue-600': nicknameStatus === 'available', 'text-red-500': nicknameStatus === 'taken'}">{{ nicknameMessage }}</div>
        </div>

        <!-- Email -->
        <div class="space-y-1.5">
          <label for="signup-email" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">Email</label>
          <div class="flex gap-2">
            <div class="relative flex-1">
              <Mail class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input
                id="signup-email"
                type="email"
                placeholder="이메일을 입력하세요"
                v-model="signupEmail"
                @input="() => { isEmailVerified = false; emailSent = false; }"
                class="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium"
                required
                :disabled="isEmailVerified"
              />
            </div>
            <button
              type="button"
              @click="handleSendVerificationCode"
              :disabled="isEmailVerified || isLoading"
              class="px-5 py-3 bg-slate-100 text-slate-700 rounded-2xl text-xs font-bold hover:bg-slate-200 transition-all disabled:opacity-50 whitespace-nowrap"
            >
              {{ isEmailVerified ? "완료" : emailSent ? "재전송" : "인증" }}
            </button>
          </div>
        </div>

        <!-- Verification Code -->
        <div v-if="emailSent && !isEmailVerified" class="space-y-1.5">
          <label for="verification-code" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">Verification Code</label>
          <div class="flex gap-2">
            <input
              id="verification-code"
              type="text"
              placeholder="6자리 인증 코드"
              v-model="verificationCode"
              maxlength="6"
              class="flex-1 px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-center tracking-[0.5em]"
            />
            <button
              type="button"
              @click="handleVerifyCode"
              :disabled="isLoading"
              class="px-6 py-3 bg-slate-900 text-white rounded-2xl text-xs font-bold hover:bg-slate-800 transition-all shadow-lg"
            >
              확인
            </button>
          </div>
        </div>

        <!-- Password -->
        <div class="space-y-1.5">
          <label for="signup-password" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">Password</label>
          <div class="relative">
            <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="signup-password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="8자 이상, 영어+특수문자 포함"
              v-model="signupPassword"
              class="w-full pl-12 pr-12 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium"
              required
            />
            <button type="button" @click="showPassword = !showPassword" class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 transition-colors">
              <component :is="showPassword ? EyeOff : Eye" class="w-4 h-4" />
            </button>
          </div>
          <p class="text-[11px] font-medium text-slate-400 ml-1 mt-1">
            8자 이상, 영어와 특수문자를 포함해야 합니다.
          </p>
        </div>

        <!-- Password Confirm -->
        <div class="space-y-1.5 pb-2">
          <label for="signup-password-confirm" class="text-xs font-bold text-slate-400 uppercase tracking-widest ml-1">Confirm Password</label>
          <div class="relative">
            <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="signup-password-confirm"
              :type="showPassword ? 'text' : 'password'"
              placeholder="비밀번호를 다시 입력하세요"
              v-model="signupPasswordConfirm"
              class="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium"
              required
            />
          </div>
          <!-- 실시간 일치 확인 메시지 -->
          <div v-if="signupPasswordConfirm" class="text-[11px] font-bold ml-1 mt-1">
            <span v-if="signupPassword === signupPasswordConfirm" class="text-blue-600">비밀번호가 일치합니다.</span>
            <span v-else class="text-red-500">비밀번호가 일치하지 않습니다.</span>
          </div>
        </div>

        <button
          type="submit"
          :disabled="isLoading || usernameStatus !== 'available' || nicknameStatus !== 'available' || !isEmailVerified"
          class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl shadow-slate-200 disabled:opacity-50 mt-2"
        >
          회원가입 완료
        </button>

        <div class="text-center pt-6 border-t border-slate-50 mt-4">
          <span class="text-slate-400 text-sm font-medium">이미 계정이 있으신가요? </span>
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-blue-600 hover:text-blue-700 text-sm font-bold ml-1 transition-colors"
          >
            로그인
          </button>
        </div>
      </form>
    </div>

    <!-- Find ID Modal -->
    <div v-if="currentModal === 'findId'" class="relative">
       <!-- Loading Overlay -->
        <div v-if="isLoading" class="absolute inset-0 bg-white/80 backdrop-blur-sm flex justify-center items-center z-10 rounded-2xl">
            <div class="flex flex-col items-center">
                <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-slate-900"></div>
                <p class="mt-4 text-slate-900 font-bold">처리 중입니다...</p>
            </div>
        </div>

      <div class="text-center mb-8">
        <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">
          아이디 찾기
        </h2>
        <p class="text-slate-500 text-sm font-medium">가입 시 사용한 이메일을 입력하세요</p>
      </div>

      <div v-if="foundId" class="space-y-6">
        <div class="bg-blue-50 border border-blue-100 p-8 rounded-2xl text-center shadow-inner">
          <p class="text-xs font-bold text-blue-400 uppercase tracking-widest mb-2">Your ID is</p>
          <p class="text-2xl text-slate-900 font-black tracking-tight">{{ foundId }}</p>
        </div>
        <button
          @click="() => { currentModal = 'login'; resetForms(); }"
          class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl shadow-slate-200"
        >
          로그인하기
        </button>
      </div>

      <form v-else @submit.prevent="handleFindId" class="space-y-5">
        <div class="space-y-1.5">
          <label for="find-id-email" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Email</label>
          <div class="flex gap-2">
            <div class="relative flex-1">
              <Mail class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input
                id="find-id-email"
                type="email"
                placeholder="이메일을 입력하세요"
                v-model="findIdEmail"
                class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium"
                required
                :disabled="findIdEmailSent"
              />
            </div>
            <button
              type="button"
              @click="handleFindIdSendCode"
              :disabled="isLoading"
              class="px-5 py-3 bg-slate-100 text-slate-700 rounded-2xl text-xs font-bold hover:bg-slate-200 transition-all whitespace-nowrap"
            >
              {{ findIdEmailSent ? "재전송" : "인증번호 받기" }}
            </button>
          </div>
        </div>
        
        <div v-if="findIdEmailSent" class="space-y-1.5">
          <label for="find-id-verification-code" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Verification Code</label>
          <div class="relative">
             <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="find-id-verification-code"
              type="text"
              placeholder="6자리 인증 코드"
              v-model="findIdVerificationCode"
              maxlength="6"
              class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-bold tracking-[0.5em] text-center"
            />
          </div>
        </div>

        <button
          v-if="findIdEmailSent"
          type="submit"
          class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl shadow-slate-200 mt-2"
          :disabled="!findIdEmailSent || isLoading"
        >
          아이디 찾기
        </button>

        <div class="text-center pt-6 border-t border-slate-50 mt-4">
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-blue-600 hover:text-blue-700 text-sm font-bold transition-colors"
          >
            로그인으로 돌아가기
          </button>
        </div>
      </form>
    </div>

    <!-- Find Password Modal -->
    <div v-if="currentModal === 'findPassword'">
      <div class="text-center mb-10">
        <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">
          비밀번호 찾기
        </h2>
        <p class="text-slate-500 text-sm font-medium">아이디와 이메일을 입력하세요</p>
      </div>

      <form @submit.prevent="handleFindPassword" class="space-y-5">
        <div class="space-y-1.5">
          <label for="find-pw-id" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">ID</label>
          <div class="relative">
            <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="find-pw-id"
              type="text"
              placeholder="가입하신 아이디를 입력하세요"
              v-model="findPwId"
              class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium"
              required
            />
          </div>
        </div>

        <div class="space-y-1.5">
          <label for="find-pw-email" class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Email</label>
          <div class="relative">
            <Mail class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              id="find-pw-email"
              type="email"
              placeholder="가입 시 사용한 이메일"
              v-model="findPwEmail"
              class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium"
              required
            />
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl shadow-slate-200 mt-4"
        >
          임시 비밀번호 발급
        </button>

        <div class="text-center pt-8 border-t border-slate-50 mt-6">
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-blue-600 hover:text-blue-700 text-sm font-bold transition-colors"
          >
            로그인으로 돌아가기
          </button>
        </div>
      </form>
    </div>
  
    </Modal>
</template>
