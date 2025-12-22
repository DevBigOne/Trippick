import { defineStore } from "pinia";
import { ref } from "vue";

export const useNotificationStore = defineStore("notification", () => {
  const isOpen = ref(false);
  const title = ref("");
  const message = ref("");
  const unreadCount = ref(0);

  function show(newTitle: string, newMessage: string, type: "success" | "error" | "info" = "info") {
    title.value = newTitle;
    message.value = newMessage;
    isOpen.value = true;
  }

  function hide() {
    isOpen.value = false;
    title.value = "";
    message.value = "";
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
    show,
    hide,
    incrementUnread,
    setUnreadCount,
    resetUnread,
  };
});
