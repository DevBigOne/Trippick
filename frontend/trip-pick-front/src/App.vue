<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { storeToRefs } from "pinia";
import Navigation from "./components/Navigation.vue";
import Footer from "./components/Footer.vue";
import AuthModals from "./components/AuthModals.vue";
import NotificationModal from "./components/NotificationModal.vue";
import { useUserStore } from "./stores/user";
import { useNotificationStore } from "./stores/notification";
import SockJS from "sockjs-client";
import Stomp from "stompjs";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const notificationStore = useNotificationStore();

const {
  isOpen: isNotificationOpen,
  title: notificationTitle,
  message: notificationMessage,
} = storeToRefs(notificationStore);

const isAuthModalOpen = ref(false);
let stompClient: any = null;

const connectNotificationSocket = () => {
  if (stompClient && stompClient.connected) return;
  
  if (!userStore.currentUser?.id) {
    console.warn("알림 소켓 연결 건너뜀: 사용자 정보 없음");
    return;
  }

  const socket = new SockJS("http://localhost:8080/ws-stomp");
  stompClient = Stomp.over(socket);
  stompClient.debug = () => {}; // 디버그 로그 끄기

  stompClient.connect({}, () => {
    console.log("전역 알림 소켓 연결 성공 (User ID: " + userStore.currentUser?.id + ")");
    
    // 내 개인 채널 구독 (초대 등 일반 알림)
    stompClient.subscribe(`/sub/user/${userStore.currentUser?.id}/notifications`, (message: any) => {
      console.log("알림 수신:", message.body);
      const data = JSON.parse(message.body);
      
      // 알림 제목 설정
      let title = "알림";
      if (data.type === 'INVITATION') title = "새로운 초대";
      else if (data.type === 'INVITATION_ACCEPT') title = "초대 수락됨";
      else if (data.type === 'INVITATION_REJECT') title = "초대 거절됨";

      notificationStore.show(title, data.message);
      notificationStore.incrementUnread(); 
    });

    // 강제 퇴장(삭제) 알림 구독
    stompClient.subscribe(`/sub/user/${userStore.currentUser?.id}/kicked`, (message: any) => {
      console.log("퇴장 알림 수신:", message.body);
      const data = JSON.parse(message.body);
      
      notificationStore.show("계획에서 제외됨", `'${data.planTitle}' 계획에서 삭제되셨습니다.`);
      
      if (route.name === 'planner-editor' && String(route.params.id) === String(data.planId)) {
        router.replace('/planner');
      }
    });
  }, (error: any) => {
    console.error("소켓 연결 에러:", error);
  });
};

const disconnectNotificationSocket = () => {
  if (stompClient) {
    stompClient.disconnect(() => {
      console.log("전역 알림 소켓 연결 해제");
    });
    stompClient = null;
  }
};

onMounted(async () => {
  await userStore.checkAuth();
  if (userStore.isLoggedIn) {
    await userStore.fetchUser();
    connectNotificationSocket();
  }
});

onUnmounted(() => {
  disconnectNotificationSocket();
});

// 로그인 상태 변경 감지
watch(() => userStore.isLoggedIn, async (isLoggedIn) => {
  if (isLoggedIn) {
    await userStore.fetchUser();
    // fetchUser 완료 후 연결 시도
    if (userStore.currentUser?.id) {
      connectNotificationSocket();
    }
  } else {
    disconnectNotificationSocket();
  }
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