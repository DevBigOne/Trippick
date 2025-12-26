<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import Navigation from "./components/Navigation.vue";
import Footer from "./components/Footer.vue";
import AuthModals from "./components/AuthModals.vue";
import ToastContainer from "./components/ToastContainer.vue";
import { useUserStore } from "./stores/user";

import { useNotificationStore } from "./stores/notification";

const router = useRouter();
const userStore = useUserStore();
const notificationStore = useNotificationStore();
const isAuthModalOpen = ref(false);

onMounted(async () => {
  await userStore.initializeAuth();
  if (userStore.isLoggedIn) {
    notificationStore.initWebSocket();
  }
});

// 유저 ID 감시하여 로그인 시 실시간 알림 자동 연결
watch(() => userStore.currentUser?.id, (newId) => {
  if (newId) {
    notificationStore.initWebSocket();
  } else {
    notificationStore.disconnectWebSocket();
  }
});

const handleNavigate = (page: string) => {
  if (page === "login") {
    isAuthModalOpen.value = true;
  } else if (page === "home") {
    router.push("/");
  } else if (page === "planner") {
    router.push("/planner");
  } else if (page === "community") {
    router.push("/community");
  } else if (page === "NoticePage") {
    router.push("/notices");
  } else if (page === "UserGuidePage") {
    router.push("/guide");
  } else if (page === "admin") {
    router.push("/admin");
  }
};

const handleMyPageClick = () => {
  if (userStore.isLoggedIn) {
    router.push("/mypage");
  } else {
    isAuthModalOpen.value = true;
  }
};
</script>

<template>
  <div class="min-h-screen flex flex-col bg-slate-50">
    <!-- Navigation에 @myPageClick 추가 -->
    <Navigation 
      @navigate="handleNavigate" 
      @myPageClick="handleMyPageClick"
      class="shrink-0" 
    />
    
    <main class="flex-1">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" @navigate="handleNavigate" />
        </transition>
      </router-view>
    </main>

    <Footer @navigate="handleNavigate" class="shrink-0" />
    
    <ToastContainer />
    <AuthModals :isOpen="isAuthModalOpen" @close="isAuthModalOpen = false" />
  </div>
</template>

<style>
@import url("https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/static/pretendard.min.css");

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

body {
  font-family: "Pretendard Variable", Pretendard, -apple-system, BlinkMacSystemFont, system-ui, Roboto, "Helvetica Neue", "Segoe UI", "Apple SD Gothic Neo", "Noto Sans KR", "Malgun Gothic", "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>
