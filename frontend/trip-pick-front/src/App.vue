<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import Navigation from "./components/Navigation.vue";
import Footer from "./components/Footer.vue";
import AuthModals from "./components/AuthModals.vue";
import NotificationModal from "./components/NotificationModal.vue";
import { useUserStore } from "./stores/user";
import { useNotificationStore } from "./stores/notification";

const router = useRouter();
const userStore = useUserStore();
const notificationStore = useNotificationStore();

const {
  isOpen: isNotificationOpen,
  title: notificationTitle,
  message: notificationMessage,
} = storeToRefs(notificationStore);

const isAuthModalOpen = ref(false);

onMounted(() => {
  userStore.checkAuth();
});

const handleNavigate = (page: string) => {
  router.push({ name: page });
};

const handleMyPageClick = () => {
  if (userStore.isLoggedIn) {
    router.push("/mypage");
  } else {
    isAuthModalOpen.value = true;
  }
};

const handleLoginSuccess = (username: string) => {
  notificationStore.show("로그인 성공", `${username}님, 환영합니다!`);
};
</script>

<template>
  <div
    class="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50"
  >
    <Navigation
      @navigate="handleNavigate"
      @my-page-click="handleMyPageClick"
    />

    <router-view />

    <Footer @navigate="handleNavigate" />

    <AuthModals
      :is-open="isAuthModalOpen"
      @close="isAuthModalOpen = false"
      @login-success="handleLoginSuccess"
    />

    <NotificationModal
      :is-open="isNotificationOpen"
      :title="notificationTitle"
      :message="notificationMessage"
      @close="notificationStore.hide()"
    />
  </div>
</template>
