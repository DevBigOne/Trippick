import { defineStore } from "pinia";
import { ref } from "vue";

export interface Toast {
  id: number;
  title: string;
  message: string;
  type: "success" | "error" | "info" | "danger" | "warning";
}

export const useNotificationStore = defineStore("notification", () => {
  // 기존 모달 상태 (호환성 유지 또는 제거 고려)
  const isOpen = ref(false);
  const title = ref("");
  const message = ref("");
  
  // 토스트 상태
  const toasts = ref<Toast[]>([]);
  let nextId = 0;
  
  const unreadCount = ref(0);

  // 기존 show: 모달 대신 토스트를 띄우도록 변경 (부드러운 마이그레이션)
  function show(newTitle: string, newMessage: string, type: "success" | "error" | "info" | "danger" | "warning" = "info") {
    addToast(newTitle, newMessage, type);
  }

  function hide() {
    isOpen.value = false;
  }

  function addToast(newTitle: string, newMessage: string, type: "success" | "error" | "info" | "danger" | "warning" = "info") {
    const id = nextId++;
    const toast = { id, title: newTitle, message: newMessage, type };
    toasts.value.push(toast);
    
    // 5초 후 자동 제거
    setTimeout(() => {
      removeToast(id);
    }, 5000);
  }

  function removeToast(id: number) {
    toasts.value = toasts.value.filter(t => t.id !== id);
  }

  function incrementUnread() {
    unreadCount.value++;
  }

  function setUnreadCount(count: number) {
    unreadCount.value = count;
  }

  function resetUnread() {
    unreadCount.value = 0;
  }

  return {
    isOpen,
    title,
    message,
    unreadCount,
    toasts, // export
    show,
    hide,
    addToast, // export
    removeToast, // export
    incrementUnread,
    setUnreadCount,
    resetUnread,
  };
});