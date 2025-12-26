<script setup lang="ts">
import { ref, watch, computed, onUnmounted } from "vue";
import { Mail, Lock, User, Eye, EyeOff, Check, ChevronRight, ShieldCheck, FileText, X as CloseIcon } from "lucide-vue-next";
import Modal from "./Modal.vue";
import { useUserStore } from "../stores/user";
import { useNotificationStore } from "../stores/notification";
import {
  signupUser,
  loginUser,
  resetPassword,
  sendVerificationCode,
  sendVerificationCodeForFindId,
  sendVerificationCodeForFindPw,
  verifyCodeAndFindId,
  verifyEmail,
  checkUsernameAvailability,
  checkNicknameAvailability,
  type UserSignUpDto,
  type UserLoginDto,
  type ResetPasswordRequestDto,
  type EmailVerificationRequestDto,
} from "../utils/api";

const props = defineProps({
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

type ModalType = "login" | "signup" | "findId" | "findPassword" | "termsView" | "privacyView";
const currentModal = ref<ModalType>("login");
const previousModal = ref<ModalType>("signup"); 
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
const isTermsAgreed = ref(false);
const isPrivacyAgreed = ref(false);

// 타이머 관련 (3분)
const timerSeconds = ref(180);
let timerInterval: any = null;

// 재전송 방지 로직 (10초)
const isResendDisabled = ref(false);
const resendTimerSeconds = ref(0);
let resendInterval: any = null;

const formatTime = computed(() => {
  const min = Math.floor(timerSeconds.value / 60);
  const sec = timerSeconds.value % 60;
  return `${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`;
});

const startTimer = () => {
  if (timerInterval) clearInterval(timerInterval);
  timerSeconds.value = 180;
  timerInterval = setInterval(() => {
    if (timerSeconds.value > 0) timerSeconds.value--;
    else clearInterval(timerInterval);
  }, 1000);
};

const startResendLockout = () => {
  if (resendInterval) clearInterval(resendInterval);
  isResendDisabled.value = true;
  resendTimerSeconds.value = 10;
  resendInterval = setInterval(() => {
    if (resendTimerSeconds.value > 0) resendTimerSeconds.value--;
    else { isResendDisabled.value = false; clearInterval(resendInterval); }
  }, 1000);
};

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval);
  if (resendInterval) clearInterval(resendInterval);
});

// 중복 확인 상태
type Status = "idle" | "checking" | "available" | "taken";
const usernameStatus = ref<Status>("idle");
const nicknameStatus = ref<Status>("idle");
const usernameMessage = ref("");
const nicknameMessage = ref("");

// Find ID/PW form
const findIdEmail = ref("");
const foundId = ref("");
const findIdVerificationCode = ref("");
const findIdEmailSent = ref(false);

const findPwEmail = ref("");
const findPwId = ref("");
const findPwVerificationCode = ref("");
const findPwEmailSent = ref(false);
const isFindPwVerified = ref(false);

// --- Methods ---

const openTerms = () => { previousModal.value = currentModal.value; currentModal.value = "termsView"; };
const openPrivacy = () => { previousModal.value = currentModal.value; currentModal.value = "privacyView"; };
const agreeTerms = () => { isTermsAgreed.value = true; currentModal.value = "signup"; };
const agreePrivacy = () => { isPrivacyAgreed.value = true; currentModal.value = "signup"; };

const handleUsernameInput = () => {
  usernameStatus.value = "checking"; usernameMessage.value = "확인 중...";
  clearTimeout(usernameTimeout);
  usernameTimeout = setTimeout(async () => {
    if (!signupId.value) { usernameStatus.value = "idle"; usernameMessage.value = ""; return; }
    try {
      const response = await checkUsernameAvailability(signupId.value);
      if (response.ok) { usernameStatus.value = "available"; usernameMessage.value = "사용 가능한 아이디입니다."; }
      else { usernameStatus.value = "taken"; usernameMessage.value = "이미 사용 중인 아이디입니다."; }
    } catch { usernameStatus.value = "idle"; usernameMessage.value = "오류 발생"; }
  }, 500);
};
let usernameTimeout: any;

const handleNicknameInput = () => {
  nicknameStatus.value = "checking"; nicknameMessage.value = "확인 중...";
  clearTimeout(nicknameTimeout);
  nicknameTimeout = setTimeout(async () => {
    if (!signupUsername.value) { nicknameStatus.value = "idle"; nicknameMessage.value = ""; return; }
    try {
      const response = await checkNicknameAvailability(signupUsername.value);
      if (response.ok) { nicknameStatus.value = "available"; nicknameMessage.value = "사용 가능한 닉네임입니다."; }
      else { nicknameStatus.value = "taken"; nicknameMessage.value = "이미 사용 중인 닉네임입니다."; }
    } catch { nicknameStatus.value = "idle"; nicknameMessage.value = "오류 발생"; }
  }, 500);
};
let nicknameTimeout: any;

const handleLogin = async () => {
  if (isLoading.value) return;
  isLoading.value = true;
  try {
    const loginData: UserLoginDto = { username: loginUsername.value, password: loginPassword.value };
    const response = await loginUser(loginData);
    userStore.login(response.accessToken);
    if (userStore.currentUser) {
      const msg = userStore.isAdmin ? "관리자님 로그인하셨습니다." : `${userStore.currentUser.nickname}님 환영합니다!`;
      notificationStore.show("로그인 성공", msg, "success");
      emit("loginSuccess", userStore.currentUser.nickname);
      handleClose();
    }
  } catch (error: any) {
    notificationStore.show("로그인 실패", error.message || "아이디 또는 비밀번호를 확인해주세요.", "error");
  } finally {
    isLoading.value = false;
  }
};

const handleSignup = async () => {
  if (!isEmailVerified.value || isLoading.value) return;
  if (signupPassword.value !== signupPasswordConfirm.value) { notificationStore.show("오류", "비밀번호가 일치하지 않습니다.", "error"); return; }
  
  isLoading.value = true;
  try {
    await signupUser({ username: signupId.value, nickname: signupUsername.value, email: signupEmail.value, password: signupPassword.value });
    notificationStore.show("회원가입 성공", "가입이 완료되었습니다!", "success");
    currentModal.value = "login";
    resetForms();
  } catch (error: any) {
    notificationStore.show("회원가입 실패", error.message || "가입 오류", "error");
  } finally { isLoading.value = false; }
};

const handleSendVerificationCode = async () => {
  if (!signupEmail.value || isResendDisabled.value) return;
  isLoading.value = true;
  try {
    const message = await sendVerificationCode(signupEmail.value);
    notificationStore.show("성공", message, "success");
    emailSent.value = true;
    startTimer();
    startResendLockout();
  } catch {
    notificationStore.show("실패", "이미 가입된 이메일이거나 전송 오류입니다.", "error");
  } finally { isLoading.value = false; }
};

const handleVerifyCode = async () => {
  if (!verificationCode.value) return;
  isLoading.value = true;
  try {
    await verifyEmail({ email: signupEmail.value, code: verificationCode.value });
    notificationStore.show("성공", "이메일 인증이 완료되었습니다.", "success");
    isEmailVerified.value = true;
    if (timerInterval) clearInterval(timerInterval);
  } catch {
    notificationStore.show("인증 실패", "코드가 올바르지 않거나 만료되었습니다.", "error");
  } finally { isLoading.value = false; }
};

const handleFindIdSendCode = async () => {
  if (!findIdEmail.value || isResendDisabled.value) return;
  isLoading.value = true;
  try {
    await sendVerificationCodeForFindId(findIdEmail.value);
    notificationStore.show("성공", "인증 코드가 발송되었습니다.", "success");
    findIdEmailSent.value = true;
    startTimer();
    startResendLockout();
  } catch { notificationStore.show("실패", "전송 실패", "error"); } finally { isLoading.value = false; }
};

const handleFindId = async () => {
  if (!findIdVerificationCode.value) return;
  isLoading.value = true;
  try {
    const response = await verifyCodeAndFindId({ email: findIdEmail.value, code: findIdVerificationCode.value });
    foundId.value = response.username;
    if (timerInterval) clearInterval(timerInterval);
  } catch { notificationStore.show("실패", "인증 코드가 올바르지 않습니다.", "error"); } finally { isLoading.value = false; }
};

const handleFindPwSendCode = async () => {
  if (!findPwEmail.value || !findPwId.value || isResendDisabled.value) return;
  isLoading.value = true;
  try {
    await sendVerificationCodeForFindPw(findPwId.value, findPwEmail.value); 
    notificationStore.show("성공", "인증 코드가 발송되었습니다.", "success");
    findPwEmailSent.value = true;
    startTimer();
    startResendLockout();
  } catch {
    notificationStore.show("실패", "회원 정보를 다시 확인해주세요.", "error");
  } finally { isLoading.value = false; }
};

const handleFindPwVerifyCode = async () => {
  if (!findPwVerificationCode.value) return;
  isLoading.value = true;
  try {
    await verifyEmail({ email: findPwEmail.value, code: findPwVerificationCode.value });
    notificationStore.show("성공", "본인 확인이 완료되었습니다.", "success");
    isFindPwVerified.value = true;
    if (timerInterval) clearInterval(timerInterval);
  } catch {
    notificationStore.show("실패", "인증 코드가 올바르지 않습니다.", "error");
  } finally { isLoading.value = false; }
};

const handleResetPassword = async () => {
  if (!isFindPwVerified.value || isLoading.value) return;
  isLoading.value = true;
  try {
    await resetPassword({ username: findPwId.value, email: findPwEmail.value });
    notificationStore.show("성공", "임시 비밀번호가 발송되었습니다. 로그인 후 변경해주세요!", "success");
    // 화면 전환 전까지 로딩 상태를 유지하여 추가 입력을 막고, 시간을 1초로 단축
    setTimeout(() => { 
      currentModal.value = "login"; 
      resetForms(); 
      isLoading.value = false;
    }, 1000);
  } catch { 
    notificationStore.show("실패", "오류 발생", "error"); 
    isLoading.value = false; 
  }
};

const resetForms = () => {
  loginUsername.value = ""; loginPassword.value = ""; signupId.value = ""; signupEmail.value = ""; signupPassword.value = "";
  signupPasswordConfirm.value = ""; signupUsername.value = ""; findIdEmail.value = ""; foundId.value = "";
  findIdEmailSent.value = false; findIdVerificationCode.value = ""; findPwEmail.value = ""; findPwId.value = "";
  findPwEmailSent.value = false; findPwVerificationCode.value = ""; isFindPwVerified.value = false;
  showPassword.value = false; isEmailVerified.value = false; emailSent.value = false; verificationCode.value = "";
  isTermsAgreed.value = false; isPrivacyAgreed.value = false;
  usernameStatus.value = "idle"; usernameMessage.value = ""; nicknameStatus.value = "idle"; nicknameMessage.value = "";
  isResendDisabled.value = false;
  if (timerInterval) clearInterval(timerInterval);
  if (resendInterval) clearInterval(resendInterval);
};

const handleClose = () => { resetForms(); currentModal.value = "login"; emit("close"); };

watch(() => props.isOpen, (newVal) => {
  if (newVal) document.body.style.overflow = "hidden";
  else document.body.style.overflow = "unset";
});
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <div class="relative">
      <div v-if="isLoading" class="absolute inset-0 bg-white/80 backdrop-blur-sm flex justify-center items-center z-50 rounded-2xl">
        <div class="flex flex-col items-center">
          <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-slate-900"></div>
          <p class="mt-4 text-slate-900 font-bold text-sm">잠시만 기다려주세요...</p>
        </div>
      </div>

      <!-- 1. Login Section -->
      <div v-if="currentModal === 'login'" class="fade-in">
        <div class="text-center mb-10">
          <h2 class="text-3xl font-black tracking-tighter text-slate-900">TripPick</h2>
          <p class="text-slate-500 mt-2 font-medium">당신만의 특별한 여행, 로그인</p>
        </div>
        <form @submit.prevent="handleLogin" class="space-y-5">
          <div class="space-y-2">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">ID</label>
            <div class="relative">
              <User class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input v-model="loginUsername" type="text" placeholder="아이디를 입력하세요" class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 shadow-inner" required />
            </div>
          </div>
          <div class="space-y-2">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Password</label>
            <div class="relative">
              <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input v-model="loginPassword" :type="showPassword ? 'text' : 'password'" placeholder="비밀번호를 입력하세요" class="w-full pl-12 pr-12 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 shadow-inner" required />
              <button type="button" @click="showPassword = !showPassword" class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"><component :is="showPassword ? EyeOff : Eye" class="w-4 h-4" /></button>
            </div>
          </div>
          <button type="submit" class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl mt-4 active:scale-[0.98]">로그인</button>
          <div class="flex justify-between px-1">
            <button type="button" @click="currentModal = 'findId'" class="text-xs font-bold text-slate-400 hover:text-slate-900 transition-colors uppercase tracking-tighter">아이디 찾기</button>
            <button type="button" @click="currentModal = 'findPassword'" class="text-xs font-bold text-slate-400 hover:text-slate-900 transition-colors uppercase tracking-tighter">비밀번호 찾기</button>
          </div>
          <div class="text-center pt-8 border-t border-slate-50 mt-6">
            <span class="text-slate-400 text-sm font-medium">아직 회원이 아니신가요? </span>
            <button type="button" @click="currentModal = 'signup'" class="text-blue-600 hover:text-blue-700 text-sm font-bold ml-1 transition-colors">회원가입</button>
          </div>
        </form>
      </div>

      <!-- 2. Signup Section -->
      <div v-if="currentModal === 'signup'" class="fade-in">
        <div class="text-center mb-8">
          <h2 class="text-3xl font-black tracking-tighter text-slate-900">TripPick</h2>
          <p class="text-slate-500 mt-2 font-medium">새로운 여행의 시작</p>
        </div>
        <form @submit.prevent="handleSignup" class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-1.5">
              <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">ID</label>
              <input v-model="signupId" type="text" @input="handleUsernameInput" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 text-sm shadow-inner" placeholder="아이디" required />
              <div v-if="usernameMessage" class="text-[10px] font-bold ml-1" :class="{'text-blue-600': usernameStatus === 'available', 'text-red-500': usernameStatus === 'taken'}">{{ usernameMessage }}</div>
            </div>
            <div class="space-y-1.5">
              <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Nickname</label>
              <input v-model="signupUsername" type="text" @input="handleNicknameInput" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 text-sm shadow-inner" placeholder="닉네임" required />
              <div v-if="nicknameMessage" class="text-[10px] font-bold ml-1" :class="{'text-blue-600': nicknameStatus === 'available', 'text-red-500': nicknameStatus === 'taken'}">{{ nicknameMessage }}</div>
            </div>
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Email</label>
            <div class="flex gap-2">
              <input v-model="signupEmail" type="email" :disabled="isEmailVerified" class="flex-1 px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white transition-all font-medium text-slate-900 text-sm shadow-inner" placeholder="이메일 주소" required />
              <button type="button" @click="handleSendVerificationCode" :disabled="isEmailVerified || isLoading || isResendDisabled" class="px-4 py-3 bg-slate-100 text-slate-700 rounded-2xl text-xs font-bold hover:bg-slate-200 transition-all whitespace-nowrap disabled:opacity-50">
                  {{ isEmailVerified ? '완료' : emailSent ? (isResendDisabled ? `재전송(${resendTimerSeconds}s)` : '재전송') : '인증번호 받기' }}
              </button>
            </div>
          </div>
          <div v-if="emailSent && !isEmailVerified" class="space-y-2 animate-in fade-in slide-in-from-top-2">
            <div class="flex gap-2">
              <input v-model="verificationCode" @keyup.enter="handleVerifyCode" type="text" maxlength="6" class="flex-1 px-4 py-3 bg-slate-50 border-blue-200 border rounded-2xl text-center tracking-[0.5em] font-bold text-slate-900 shadow-inner" placeholder="000000" />
              <button type="button" @click="handleVerifyCode" class="px-6 py-3 bg-slate-900 text-white rounded-2xl text-xs font-bold active:scale-95">확인</button>
            </div>
            <div class="flex justify-between items-center px-1 text-[11px] font-bold">
              <p :class="timerSeconds < 60 ? 'text-red-500' : 'text-slate-400'">유효 시간: {{ formatTime }}</p>
              <p v-if="timerSeconds === 0" class="text-red-500">만료되었습니다.</p>
            </div>
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Password</label>
            <input v-model="signupPassword" type="password" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 text-sm shadow-inner" placeholder="비밀번호 (8자 이상, 영문+특수문자)" required />
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-widest ml-1">Confirm Password</label>
            <input v-model="signupPasswordConfirm" type="password" class="w-full px-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:bg-white transition-all font-medium text-slate-900 text-sm shadow-inner" placeholder="비밀번호 확인" required />
            <div v-if="signupPasswordConfirm" class="text-[10px] font-bold ml-1">
              <span v-if="signupPassword === signupPasswordConfirm" class="text-blue-600">일치합니다</span>
              <span v-else class="text-red-500">일치하지 않습니다</span>
            </div>
          </div>
          <div class="pt-4 border-t border-slate-50 space-y-3">
            <div class="flex items-center justify-between p-3 bg-slate-50 rounded-xl group hover:bg-slate-100 transition-all">
              <div class="flex items-center gap-3">
                <div class="w-5 h-5 rounded border border-slate-300 flex items-center justify-center transition-colors" :class="{'bg-blue-600 border-blue-600': isTermsAgreed}"><Check v-if="isTermsAgreed" class="w-3 h-3 text-white" /></div>
                <span class="text-xs font-bold text-slate-700">이용약관 동의 (필수)</span>
              </div>
              <button type="button" @click="openTerms" class="text-[10px] font-black text-blue-600 uppercase tracking-widest hover:underline">View</button>
            </div>
            <div class="flex items-center justify-between p-3 bg-slate-50 rounded-xl group hover:bg-slate-100 transition-all">
              <div class="flex items-center gap-3">
                <div class="w-5 h-5 rounded border border-slate-300 flex items-center justify-center transition-colors" :class="{'bg-blue-600 border-blue-600': isPrivacyAgreed}"><Check v-if="isPrivacyAgreed" class="w-3 h-3 text-white" /></div>
                <span class="text-xs font-bold text-slate-700">개인정보 처리방침 동의 (필수)</span>
              </div>
              <button type="button" @click="openPrivacy" class="text-[10px] font-black text-blue-600 uppercase tracking-widest hover:underline">View</button>
            </div>
          </div>
          <button type="submit" :disabled="!isTermsAgreed || !isPrivacyAgreed || !isEmailVerified || isLoading" class="w-full py-4 bg-slate-900 text-white rounded-2xl hover:bg-slate-800 transition-all font-bold text-lg shadow-xl disabled:opacity-20 mt-4 active:scale-95">회원가입 완료</button>
          <div class="text-center pt-4"><button type="button" @click="currentModal = 'login'" class="text-slate-400 text-xs font-bold hover:text-slate-600 transition-colors">로그인으로 돌아가기</button></div>
        </form>
      </div>

      <!-- 3. Terms View Section -->
      <div v-if="currentModal === 'termsView'" class="fade-in">
        <div class="flex items-center gap-3 mb-8">
          <FileText class="w-6 h-6 text-blue-600" />
          <h2 class="text-2xl font-black text-slate-900">이용약관</h2>
        </div>
        <div class="h-[50vh] overflow-y-auto p-6 bg-slate-50 rounded-2xl text-sm text-slate-600 leading-relaxed mb-8 space-y-6 scrollbar-hide">
          <section><h3 class="font-bold text-slate-900 mb-2 text-base">제1조 (목적)</h3><p>본 약관은 TripPick이 제공하는 여행 플래너 서비스의 이용과 관련하여 회사와 이용자의 권리, 의무를 규정함을 목적으로 합니다.</p></section>
          <section><h3 class="font-bold text-slate-900 mb-2 text-base">제7조 (저작권 및 Fork)</h3><div class="bg-white p-4 rounded-xl border border-slate-100 font-medium text-slate-800 shadow-sm">회원이 게시한 게시물은 서비스의 핵심 기능인 <strong>'Fork(가져오기)'</strong>를 통해 다른 회원이 복사할 수 있음에 동의합니다.</div></section>
          <p class="text-xs text-slate-400 border-t pt-4 font-medium text-center">상세 내용은 푸터의 이용약관에서 확인 가능합니다.</p>
        </div>
        <button @click="agreeTerms" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold text-lg shadow-xl hover:bg-slate-800 transition-all">내용을 확인했습니다</button>
      </div>

      <!-- 4. Privacy View Section -->
      <div v-if="currentModal === 'privacyView'" class="fade-in">
        <div class="flex items-center gap-3 mb-8">
          <ShieldCheck class="w-6 h-6 text-indigo-600" />
          <h2 class="text-2xl font-black text-slate-900">개인정보 처리방침</h2>
        </div>
        <div class="h-[50vh] overflow-y-auto p-6 bg-slate-50 rounded-2xl text-sm text-slate-600 leading-relaxed mb-8 space-y-6 scrollbar-hide">
          <section><h3 class="font-bold text-slate-900 mb-2 text-base">수집 항목</h3><p class="font-medium">필수: 이메일, 비밀번호, 닉네임<br/>서비스 이용 시: 여행 계획, 로그, IP 주소 등</p></section>
          <section><h3 class="font-bold text-slate-900 mb-2 text-base">이용 목적</h3><p class="font-medium">서비스 제공, 회원 관리, 통계 분석 및 고객 지원 활용</p></section>
          <p class="text-xs text-slate-400 border-t pt-4 font-medium text-center">상세 내용은 푸터의 개인정보 처리방침에서 확인 가능합니다.</p>
        </div>
        <button @click="agreePrivacy" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold text-lg shadow-xl hover:bg-slate-800 transition-all">내용을 확인했습니다</button>
      </div>

      <!-- 5. Find ID Section -->
      <div v-if="currentModal === 'findId'" class="fade-in">
        <div class="text-center mb-8">
          <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">아이디 찾기</h2>
          <p class="text-slate-500 text-sm font-medium">가입 시 사용한 이메일을 입력하세요</p>
        </div>
        <div v-if="foundId" class="space-y-6 animate-in zoom-in-95 duration-300">
          <div class="bg-blue-50 border border-blue-100 p-8 rounded-2xl text-center shadow-inner">
            <p class="text-xs font-bold text-blue-400 uppercase tracking-widest mb-2">Your ID is</p>
            <p class="text-2xl text-slate-900 font-black tracking-tight">{{ foundId }}</p>
          </div>
          <button @click="() => { currentModal = 'login'; resetForms(); }" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold text-lg shadow-xl transition-all hover:bg-slate-800">로그인하기</button>
        </div>
        <form v-else @submit.prevent="handleFindId" class="space-y-5">
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Email</label>
            <div class="flex gap-2">
              <input v-model="findIdEmail" type="email" placeholder="이메일 주소" class="flex-1 px-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium text-slate-900 shadow-inner" required :disabled="findIdEmailSent" />
              <button type="button" @click="handleFindIdSendCode" :disabled="isLoading || isResendDisabled" class="px-5 py-3 bg-slate-100 text-slate-700 rounded-2xl text-xs font-bold hover:bg-slate-200 transition-all whitespace-nowrap disabled:opacity-50">
                  {{ findIdEmailSent ? (isResendDisabled ? `재전송(${resendTimerSeconds}s)` : '재전송') : '인증번호 받기' }}
              </button>
            </div>
          </div>
          <div v-if="findIdEmailSent" class="space-y-2 animate-in fade-in slide-in-from-top-2">
            <div class="flex gap-2">
              <input v-model="findIdVerificationCode" @keyup.enter="handleFindId" type="text" maxlength="6" class="flex-1 px-4 py-3.5 bg-slate-50 border border-blue-200 rounded-2xl text-center tracking-[0.5em] font-bold text-slate-900 shadow-inner" placeholder="000000" />
              <button type="button" @click="handleFindId" class="px-6 py-3 bg-slate-900 text-white rounded-2xl text-xs font-bold active:scale-95">확인</button>
            </div>
            <div class="flex justify-between items-center px-1 text-[11px] font-bold">
              <p :class="timerSeconds < 60 ? 'text-red-500' : 'text-slate-400'">유효 시간: {{ formatTime }}</p>
              <p v-if="timerSeconds === 0" class="text-red-500">만료되었습니다.</p>
            </div>
          </div>
          <div class="text-center pt-6 border-t border-slate-50 mt-4"><button type="button" @click="currentModal = 'login'" class="text-blue-600 text-sm font-bold hover:underline transition-colors">로그인으로 돌아가기</button></div>
        </form>
      </div>

      <!-- 6. Find Password Section -->
      <div v-if="currentModal === 'findPassword'" class="fade-in">
        <div class="text-center mb-10">
          <h2 class="text-3xl font-black tracking-tighter text-slate-900 mb-2">비밀번호 찾기</h2>
          <p class="text-slate-500 text-sm font-medium">아이디와 이메일을 입력하세요</p>
        </div>
        <form @submit.prevent="handleResetPassword" class="space-y-5">
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">ID</label>
            <input v-model="findPwId" type="text" placeholder="가입하신 아이디" class="w-full px-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium text-slate-900 shadow-inner" required :disabled="isFindPwVerified" />
          </div>
          <div class="space-y-1.5">
            <label class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] ml-1">Email</label>
            <div class="flex gap-2">
              <input v-model="findPwEmail" type="email" placeholder="가입하신 이메일" class="flex-1 px-4 py-3.5 bg-slate-50 border border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 transition-all font-medium text-slate-900 shadow-inner" required :disabled="findPwEmailSent || isFindPwVerified" />
              <button type="button" @click="handleFindPwSendCode" :disabled="isLoading || isResendDisabled || isFindPwVerified" class="px-5 py-3 bg-slate-100 text-slate-700 rounded-2xl text-xs font-bold hover:bg-slate-200 transition-all whitespace-nowrap disabled:opacity-50">
                  {{ isFindPwVerified ? '완료' : findPwEmailSent ? (isResendDisabled ? `재전송(${resendTimerSeconds}s)` : '재전송') : '인증번호 받기' }}
              </button>
            </div>
          </div>
          <div v-if="findPwEmailSent && !isFindPwVerified" class="space-y-2 animate-in fade-in slide-in-from-top-2">
            <div class="flex gap-2">
              <input v-model="findPwVerificationCode" @keyup.enter="handleFindPwVerifyCode" type="text" maxlength="6" class="flex-1 px-4 py-3.5 bg-slate-50 border border-blue-200 rounded-2xl focus:outline-none focus:bg-white text-center font-black tracking-[0.5em] text-slate-900 shadow-inner" placeholder="000000" />
              <button type="button" @click="handleFindPwVerifyCode" class="px-6 py-3 bg-slate-900 text-white rounded-2xl text-xs font-bold active:scale-95">확인</button>
            </div>
            <div class="flex justify-between items-center px-1 text-[11px] font-bold">
              <p :class="timerSeconds < 60 ? 'text-red-500' : 'text-slate-400'">유효 시간: {{ formatTime }}</p>
            </div>
          </div>
          <button v-if="isFindPwVerified" type="submit" :disabled="isLoading" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold text-lg shadow-xl active:scale-[0.98] disabled:opacity-50 disabled:cursor-not-allowed transition-all">임시 비밀번호 발급</button>
          <div class="text-center pt-8 border-t border-slate-50 mt-6"><button type="button" @click="currentModal = 'login'" class="text-blue-600 text-sm font-bold hover:underline transition-colors">로그인으로 돌아가기</button></div>
        </form>
      </div>
    </div>
  </Modal>
</template>

<style scoped>
.fade-in { animation: fadeIn 0.3s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.scrollbar-hide::-webkit-scrollbar { display: none; }
</style>
