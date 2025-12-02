<script setup lang="ts">
import { ref } from "vue";
import { Mail, Lock, User, Eye, EyeOff } from "lucide-vue-next";
import Modal from "./Modal.vue";
import { useUserStore } from "../stores/user";

defineProps<{
  isOpen: boolean;
}>();

const emit = defineEmits<{
  (e: "close"): void;
  (e: "loginSuccess", username: string): void;
}>();

const userStore = useUserStore();

type ModalType = "login" | "signup" | "findId" | "findPassword";
const currentModal = ref<ModalType>("login");
const showPassword = ref(false);

// Login form
const loginEmail = ref("");
const loginPassword = ref("");

// Signup form
const signupId = ref("");
const signupUsername = ref("");
const signupEmail = ref("");
const signupPassword = ref("");
const signupPasswordConfirm = ref("");
const verificationCode = ref("");
const generatedCode = ref("");
const isEmailVerified = ref(false);
const emailSent = ref(false);

// Find ID form
const findIdEmail = ref("");
const foundId = ref("");

// Find Password form
const findPwEmail = ref("");
const findPwId = ref("");
const resetSuccess = ref(false);

const handleLogin = () => {
  const users = JSON.parse(localStorage.getItem("trippick_users") || "[]");
  const user = users.find(
    (u: any) =>
      u.email === loginEmail.value && u.password === loginPassword.value
  );

  if (user) {
    userStore.login(user);
    emit("loginSuccess", user.username);
    handleClose();
  } else {
    alert("아이디 또는 비밀번호가 올바르지 않습니다.");
  }
};

const handleSignup = () => {
  if (!isEmailVerified.value) {
    alert("이메일 인증을 완료해주세요.");
    return;
  }

  if (signupPassword.value !== signupPasswordConfirm.value) {
    alert("비밀번호가 일치하지 않습니다.");
    return;
  }

  // 비밀번호 검증: 8자 이상, 영어와 특수문자 필수
  const passwordRegex =
    /^(?=.*[A-Za-z])(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!passwordRegex.test(signupPassword.value)) {
    alert("비밀번호는 8자 이상이며, 영어와 특수문자를 포함해야 합니다.");
    return;
  }

  const users = JSON.parse(localStorage.getItem("trippick_users") || "[]");

  if (users.some((u: any) => u.email === signupEmail.value)) {
    alert("이미 존재하는 이메일입니다.");
    return;
  }

  const newUser = {
    id: signupId.value,
    email: signupEmail.value,
    password: signupPassword.value,
    username: signupUsername.value,
    createdAt: new Date().toISOString(),
  };

  users.push(newUser);
  localStorage.setItem("trippick_users", JSON.stringify(users));

  alert("회원가입이 완료되었습니다!");
  currentModal.value = "login";
  resetForms();
};

const handleFindId = () => {
  const users = JSON.parse(localStorage.getItem("trippick_users") || "[]");
  const user = users.find((u: any) => u.email === findIdEmail.value);

  if (user) {
    foundId.value = user.email; // Using email as ID for now based on React code logic which seemed to mix them or use email as ID
  } else {
    alert("해당 이메일로 가입된 계정을 찾을 수 없습니다.");
  }
};

const handleFindPassword = () => {
  const users = JSON.parse(localStorage.getItem("trippick_users") || "[]");
  const userIndex = users.findIndex(
    (u: any) => u.email === findPwId.value && u.email === findPwEmail.value
  );

  if (userIndex !== -1) {
    const tempPassword = Math.random().toString(36).slice(-8);
    users[userIndex].password = tempPassword;
    localStorage.setItem("trippick_users", JSON.stringify(users));

    alert(`임시 비밀번호: ${tempPassword}\n로그인 후 비밀번호를 변경해주세요.`);
    resetSuccess.value = true;
    setTimeout(() => {
      currentModal.value = "login";
      resetSuccess.value = false;
    }, 2000);
  } else {
    alert("입력하신 정보와 일치하는 계정을 찾을 수 없습니다.");
  }
};

const handleSendVerificationCode = () => {
  if (!signupEmail.value) {
    alert("이메일을 입력해주세요.");
    return;
  }

  const users = JSON.parse(localStorage.getItem("trippick_users") || "[]");
  if (users.some((u: any) => u.email === signupEmail.value)) {
    alert("이미 존재하는 이메일입니다.");
    return;
  }

  // 6자리 인증 코드 생성
  const code = Math.floor(100000 + Math.random() * 900000).toString();
  generatedCode.value = code;
  emailSent.value = true;

  // 실제로는 이메일로 전송되지만, 데모이므로 alert로 표시
  alert(
    `인증 코드가 발송되었습니다.\n\n[데모 모드] 인증 코드: ${code}\n\n실제 서비스에서는 이메일로 발송됩니다.`
  );
};

const handleVerifyCode = () => {
  if (verificationCode.value === generatedCode.value) {
    isEmailVerified.value = true;
    alert("이메일 인증이 완료되었습니다!");
  } else {
    alert("인증 코드가 일치하지 않습니다.");
  }
};

const resetForms = () => {
  loginEmail.value = "";
  loginPassword.value = "";
  signupId.value = "";
  signupEmail.value = "";
  signupPassword.value = "";
  signupPasswordConfirm.value = "";
  signupUsername.value = "";
  findIdEmail.value = "";
  foundId.value = "";
  findPwEmail.value = "";
  findPwId.value = "";
  showPassword.value = false;
  isEmailVerified.value = false;
  emailSent.value = false;
  verificationCode.value = "";
  generatedCode.value = "";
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
      <div class="text-center mb-6">
        <h2
          class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
        >
          TripPick 로그인
        </h2>
        <p class="text-gray-500 mt-2">여행 계획을 시작하려면 로그인하세요</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-4">
        <div class="space-y-2">
          <label for="email" class="text-sm font-medium text-gray-700"
            >이메일</label
          >
          <div class="relative">
            <Mail
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="email"
              type="email"
              placeholder="이메일을 입력하세요"
              v-model="loginEmail"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <div class="space-y-2">
          <label for="password" class="text-sm font-medium text-gray-700"
            >비밀번호</label
          >
          <div class="relative">
            <Lock
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="비밀번호를 입력하세요"
              v-model="loginPassword"
              class="w-full pl-10 pr-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
            <button
              type="button"
              @click="showPassword = !showPassword"
              class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              <component :is="showPassword ? EyeOff : Eye" class="w-4 h-4" />
            </button>
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          로그인
        </button>

        <div class="flex justify-between text-sm">
          <button
            type="button"
            @click="currentModal = 'findId'"
            class="text-gray-600 hover:text-purple-600"
          >
            아이디 찾기
          </button>
          <button
            type="button"
            @click="currentModal = 'findPassword'"
            class="text-gray-600 hover:text-purple-600"
          >
            비밀번호 찾기
          </button>
        </div>

        <div class="text-center pt-4 border-t border-gray-100">
          <span class="text-gray-600 text-sm">계정이 없으신가요? </span>
          <button
            type="button"
            @click="currentModal = 'signup'"
            class="text-purple-600 hover:underline text-sm font-medium"
          >
            회원가입
          </button>
        </div>
      </form>
    </div>

    <!-- Signup Modal -->
    <div v-if="currentModal === 'signup'">
      <div class="text-center mb-6">
        <h2
          class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
        >
          TripPick 회원가입
        </h2>
        <p class="text-gray-500 mt-2">새로운 여행의 시작</p>
      </div>

      <form @submit.prevent="handleSignup" class="space-y-4">
        <div class="space-y-2">
          <label for="signup-id" class="text-sm font-medium text-gray-700"
            >아이디</label
          >
          <div class="relative">
            <User
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="signup-id"
              type="text"
              placeholder="아이디를 입력하세요"
              v-model="signupId"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <div class="space-y-2">
          <label for="signup-username" class="text-sm font-medium text-gray-700"
            >닉네임</label
          >
          <div class="relative">
            <User
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="signup-username"
              type="text"
              placeholder="닉네임을 입력하세요"
              v-model="signupUsername"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <div class="space-y-2">
          <label for="signup-email" class="text-sm font-medium text-gray-700"
            >이메일</label
          >
          <div class="flex gap-2">
            <div class="relative flex-1">
              <Mail
                class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
              />
              <input
                id="signup-email"
                type="email"
                placeholder="이메일을 입력하세요"
                v-model="signupEmail"
                @input="
                  () => {
                    isEmailVerified = false;
                    emailSent = false;
                  }
                "
                class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
                required
                :disabled="isEmailVerified"
              />
            </div>
            <button
              type="button"
              @click="handleSendVerificationCode"
              :disabled="isEmailVerified"
              class="px-3 py-2 border border-gray-300 rounded-md text-sm font-medium hover:bg-gray-50 disabled:opacity-50"
              :class="{ 'bg-gray-100': isEmailVerified }"
            >
              {{ isEmailVerified ? "인증완료" : emailSent ? "재전송" : "인증" }}
            </button>
          </div>
        </div>

        <div v-if="emailSent && !isEmailVerified" class="space-y-2">
          <label
            for="verification-code"
            class="text-sm font-medium text-gray-700"
            >인증 코드</label
          >
          <div class="flex gap-2">
            <input
              id="verification-code"
              type="text"
              placeholder="6자리 인증 코드"
              v-model="verificationCode"
              maxlength="6"
              class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
            />
            <button
              type="button"
              @click="handleVerifyCode"
              class="px-3 py-2 bg-gray-900 text-white rounded-md text-sm font-medium hover:bg-gray-800"
            >
              확인
            </button>
          </div>
        </div>

        <div class="space-y-2">
          <label for="signup-password" class="text-sm font-medium text-gray-700"
            >비밀번호</label
          >
          <div class="relative">
            <Lock
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="signup-password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="8자 이상, 영어+특수문자 포함"
              v-model="signupPassword"
              class="w-full pl-10 pr-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
            <button
              type="button"
              @click="showPassword = !showPassword"
              class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              <component :is="showPassword ? EyeOff : Eye" class="w-4 h-4" />
            </button>
          </div>
          <p class="text-xs text-gray-500">
            8자 이상, 영어와 특수문자를 포함해야 합니다.
          </p>
        </div>

        <div class="space-y-2">
          <label
            for="signup-password-confirm"
            class="text-sm font-medium text-gray-700"
            >비밀번호 확인</label
          >
          <div class="relative">
            <Lock
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="signup-password-confirm"
              :type="showPassword ? 'text' : 'password'"
              placeholder="비밀번호를 다시 입력하세요"
              v-model="signupPasswordConfirm"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          회원가입
        </button>

        <div class="text-center pt-4 border-t border-gray-100">
          <span class="text-gray-600 text-sm">이미 계정이 있으신가요? </span>
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-purple-600 hover:underline text-sm font-medium"
          >
            로그인
          </button>
        </div>
      </form>
    </div>

    <!-- Find ID Modal -->
    <div v-if="currentModal === 'findId'">
      <div class="text-center mb-6">
        <h2
          class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
        >
          아이디 찾기
        </h2>
        <p class="text-gray-500 mt-2">가입 시 사용한 이메일을 입력하세요</p>
      </div>

      <div v-if="foundId" class="space-y-4">
        <div class="bg-purple-50 p-4 rounded-lg text-center">
          <p class="text-gray-600 mb-2">회원님의 아이디는</p>
          <p class="text-xl text-purple-600 font-bold">{{ foundId }}</p>
        </div>
        <button
          @click="
            () => {
              currentModal = 'login';
              foundId = '';
            }
          "
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          로그인하기
        </button>
      </div>

      <form v-else @submit.prevent="handleFindId" class="space-y-4">
        <div class="space-y-2">
          <label for="find-id-email" class="text-sm font-medium text-gray-700"
            >이메일</label
          >
          <div class="relative">
            <Mail
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="find-id-email"
              type="email"
              placeholder="이메일을 입력하세요"
              v-model="findIdEmail"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          아이디 찾기
        </button>

        <div class="text-center pt-4 border-t border-gray-100">
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-purple-600 hover:underline text-sm font-medium"
          >
            로그인으로 돌아가기
          </button>
        </div>
      </form>
    </div>

    <!-- Find Password Modal -->
    <div v-if="currentModal === 'findPassword'">
      <div class="text-center mb-6">
        <h2
          class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
        >
          비밀번호 찾기
        </h2>
        <p class="text-gray-500 mt-2">아이디와 이메일을 입력하세요</p>
      </div>

      <form @submit.prevent="handleFindPassword" class="space-y-4">
        <div class="space-y-2">
          <label for="find-pw-id" class="text-sm font-medium text-gray-700"
            >아이디 (이메일)</label
          >
          <div class="relative">
            <Mail
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="find-pw-id"
              type="email"
              placeholder="아이디(이메일)를 입력하세요"
              v-model="findPwId"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <div class="space-y-2">
          <label for="find-pw-email" class="text-sm font-medium text-gray-700"
            >가입 이메일</label
          >
          <div class="relative">
            <Mail
              class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
            />
            <input
              id="find-pw-email"
              type="email"
              placeholder="가입 시 사용한 이메일"
              v-model="findPwEmail"
              class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              required
            />
          </div>
        </div>

        <button
          type="submit"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          임시 비밀번호 발급
        </button>

        <div class="text-center pt-4 border-t border-gray-100">
          <button
            type="button"
            @click="currentModal = 'login'"
            class="text-purple-600 hover:underline text-sm font-medium"
          >
            로그인으로 돌아가기
          </button>
        </div>
      </form>
    </div>
  </Modal>
</template>
