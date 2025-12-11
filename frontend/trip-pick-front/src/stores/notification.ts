import { defineStore } from "pinia";
import { ref } from "vue";

export const useNotificationStore = defineStore("notification", () => {
  const isOpen = ref(false);
  const title = ref("");
  const message = ref("");

  function show(newTitle: string, newMessage: string) {
    title.value = newTitle;
    message.value = newMessage;
    isOpen.value = true;
  }

  function hide() {
    isOpen.value = false;
    title.value = "";
    message.value = "";
  }

  return {
    isOpen,
    title,
    message,
    show,
    hide,
  };
});
