<script setup lang="ts">
import { storeToRefs } from "pinia";
import { useNotificationStore } from "../stores/notification";
import { X, CheckCircle, AlertCircle, Info } from "lucide-vue-next";

const notificationStore = useNotificationStore();
const { toasts } = storeToRefs(notificationStore);

const remove = (id: number) => {
  notificationStore.removeToast(id);
};
</script>

<template>
  <div class="fixed top-20 right-4 z-[9999] flex flex-col gap-3 pointer-events-none w-full max-w-sm">
    <TransitionGroup name="toast">
      <div
        v-for="toast in toasts"
        :key="toast.id"
        class="pointer-events-auto bg-white/90 backdrop-blur-md border rounded-xl shadow-lg p-4 flex items-start gap-3 transition-all duration-300 hover:scale-[1.02]"
        :class="{
          'border-blue-200 bg-blue-50/80': toast.type === 'info',
          'border-green-200 bg-green-50/80': toast.type === 'success',
          'border-orange-200 bg-orange-50/80': toast.type === 'error' || toast.type === 'warning',
          'border-red-200 bg-red-50/80': toast.type === 'danger'
        }"
      >
        <div class="flex-shrink-0 mt-0.5">
          <CheckCircle v-if="toast.type === 'success'" class="w-5 h-5 text-green-500" />
          <AlertCircle v-else-if="toast.type === 'error' || toast.type === 'warning'" class="w-5 h-5 text-orange-500" />
          <AlertCircle v-else-if="toast.type === 'danger'" class="w-5 h-5 text-red-500" />
          <Info v-else class="w-5 h-5 text-blue-500" />
        </div>

        <div class="flex-1 min-w-0">
          <h4 class="text-sm font-bold text-gray-900 leading-none mb-1">{{ toast.title }}</h4>
          <p class="text-sm text-gray-600 leading-snug break-words">{{ toast.message }}</p>
        </div>

        <button 
          @click="remove(toast.id)"
          class="flex-shrink-0 text-gray-400 hover:text-gray-600 transition-colors"
        >
          <X class="w-4 h-4" />
        </button>
      </div>
    </TransitionGroup>
  </div>
</template>

<style scoped>
.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}
.toast-enter-from {
  opacity: 0;
  transform: translateX(30px);
}
.toast-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
