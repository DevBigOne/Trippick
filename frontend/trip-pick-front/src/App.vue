<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import Navigation from "./components/Navigation.vue";
import Footer from "./components/Footer.vue";
import AuthModals from "./components/AuthModals.vue";
import { useUserStore } from "./stores/user";

const router = useRouter();
const userStore = useUserStore();
const isAuthModalOpen = ref(false);

onMounted(() => {
  userStore.checkAuth();
});

const handleNavigate = (page: string) => {
  router.push({ name: page });
};

const handleLogout = () => {
  userStore.logout();
  router.push("/");
};

const handleMyPageClick = () => {
  if (userStore.currentUser) {
    router.push("/mypage");
  } else {
    isAuthModalOpen.value = true;
  }
};

const handleLoginSuccess = (username: string) => {
  console.log(`User ${username} logged in successfully`);
  // AuthModals handles closing itself via emit('close') which sets isAuthModalOpen to false
};
</script>

<template>
  <div
    class="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50"
  >
    <Navigation
      :current-user="userStore.currentUser"
      @navigate="handleNavigate"
      @logout="handleLogout"
      @my-page-click="handleMyPageClick"
    />

    <router-view />

    <Footer @navigate="handleNavigate" />

    <AuthModals
      :is-open="isAuthModalOpen"
      @close="isAuthModalOpen = false"
      @login-success="handleLoginSuccess"
    />
  </div>
</template>
