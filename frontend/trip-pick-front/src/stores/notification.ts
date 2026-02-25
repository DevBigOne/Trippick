import { defineStore } from "pinia";
import { ref } from "vue";
import SockJS from "sockjs-client";
import Stomp from "stompjs";
import { useUserStore } from "./user";
import { getUnreadCount as fetchUnreadCountApi } from "@/api/notification";

export interface Toast {
  id: number;
  title: string;
  message: string;
  type: "success" | "error" | "info" | "danger" | "warning";
}

export const useNotificationStore = defineStore("notification", () => {
  const isOpen = ref(false);
  const title = ref("");
  const message = ref("");
  const toasts = ref<Toast[]>([]);
  let nextId = 0;
  const unreadCount = ref(0);

  let stompClient: any = null;
  const isConnecting = ref(false);

  function show(newTitle: string, newMessage: string, type: "success" | "error" | "info" | "danger" | "warning" = "info") {
    addToast(newTitle, newMessage, type);
  }

  function addToast(newTitle: string, newMessage: string, type: "success" | "error" | "info" | "danger" | "warning" = "info") {
    const id = nextId++;
    toasts.value.push({ id, title: newTitle, message: newMessage, type });
    setTimeout(() => { removeToast(id); }, 5000);
  }

  function removeToast(id: number) {
    toasts.value = toasts.value.filter(t => t.id !== id);
  }

  function incrementUnread() { unreadCount.value++; }
  function setUnreadCount(count: number) { unreadCount.value = count; }
  function resetUnread() { unreadCount.value = 0; }

  async function fetchUnreadCount() {
    try {
      const { data } = await fetchUnreadCountApi();
      unreadCount.value = data;
    } catch (error) {
      console.error("미확인 알림 수 조회 실패:", error);
    }
  }

  // --- WebSocket Logic ---
  function initWebSocket() {
    const userStore = useUserStore();
    if (!userStore.isLoggedIn || !userStore.currentUser?.id) return;
    if ((stompClient && stompClient.connected) || isConnecting.value) return;

    // 초기 카운트 동기화
    fetchUnreadCount();

    isConnecting.value = true;
    const wsUrl = (import.meta.env.VITE_VUE_API_URL || "http://localhost:8080/api").replace("/api", "");
    const socket = new SockJS(`${wsUrl}/ws-stomp`);
    stompClient = Stomp.over(socket);
    stompClient.debug = () => { };

    const headers = {
      Authorization: `Bearer ${userStore.token}`
    };

    stompClient.connect(headers,
      () => {
        isConnecting.value = false;
        console.log("Global Notification Connected");

        if (stompClient && stompClient.connected) {
          stompClient.subscribe(`/sub/user/${userStore.currentUser!.id}/notifications`, (message: any) => {
            const data = JSON.parse(message.body);

            // 1. 미확인 알림 수 증가 (종 아이콘 변화 유도)
            incrementUnread();

            // 2. 알림 유형별 타이틀 및 타입 설정
            let toastTitle = "새 알림";
            let toastType: "info" | "success" | "warning" | "danger" = "info";

            switch (data.type) {
              case "COMMENT":
                toastTitle = "새로운 댓글";
                break;
              case "REPLY":
                toastTitle = "새로운 답글";
                toastType = "success"; // 답글은 조금 더 긍정적인 색상으로
                break;
              case "LIKE":
                toastTitle = "좋아요";
                break;
              case "COMMUNITY_FORK":
                toastTitle = "계획 복제";
                toastType = "success";
                break;
              case "INVITE":
                toastTitle = "초대장 도착";
                toastType = "success";
                break;
              case "INVITATION_ACCEPT":
                toastTitle = "초대 수락";
                toastType = "success";
                break;
              case "INVITATION_REJECT":
                toastTitle = "초대 거절";
                toastType = "warning";
                break;
              case "KICK":
                toastTitle = "참여 제외";
                toastType = "danger";
                break;
            }

            // 3. 실시간 토스트 띄우기
            addToast(toastTitle, data.message, toastType);
          });
        }
      },
      (error: any) => {
        isConnecting.value = false;
        console.error("WebSocket Connection Error:", error);
        // 연결 실패 시 재시도 로직 (선택 사항)
        setTimeout(() => isConnecting.value = false, 5000);
      }
    );
  }

  function disconnectWebSocket() {
    if (stompClient) {
      if (stompClient.connected) {
        stompClient.disconnect(() => {
          console.log("Global Notification Disconnected");
        });
      }
      stompClient = null;
    }
    isConnecting.value = false;
  }

  return {
    isOpen, title, message, unreadCount, toasts,
    show, addToast, removeToast, incrementUnread, setUnreadCount, resetUnread, fetchUnreadCount,
    initWebSocket, disconnectWebSocket
  };
});