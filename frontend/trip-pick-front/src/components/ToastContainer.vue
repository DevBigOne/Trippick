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
  <div class="fixed top-24 right-6 z-[9999] flex flex-col gap-4 pointer-events-none w-full max-w-md">
    <TransitionGroup name="toast">
      <div
        v-for="toast in toasts"
        :key="toast.id"
        class="pointer-events-auto bg-white/95 backdrop-blur-xl border rounded-2xl shadow-2xl p-5 flex items-start gap-4 transition-all duration-300 hover:scale-[1.02] ring-1 ring-black/5"
        :class="{
          'border-blue-100 bg-white': toast.type === 'info',
          'border-green-100 bg-white': toast.type === 'success',
          'border-orange-100 bg-white': toast.type === 'error' || toast.type === 'warning',
          'border-red-100 bg-white': toast.type === 'danger'
        }"
      >
        <div class="flex-shrink-0 mt-1">
          <CheckCircle v-if="toast.type === 'success'" class="w-6 h-6 text-green-500" />
          <AlertCircle v-else-if="toast.type === 'error' || toast.type === 'warning'" class="w-6 h-6 text-orange-500" />
          <AlertCircle v-else-if="toast.type === 'danger'" class="w-6 h-6 text-red-500" />
          <Info v-else class="w-6 h-6 text-blue-500" />
        </div>

        <div class="flex-1 min-w-0">
          <h4 class="text-base font-black text-slate-900 leading-tight mb-1.5">{{ toast.title }}</h4>
          <p class="text-sm text-slate-600 leading-relaxed font-medium break-words">{{ toast.message }}</p>
        </div>

        <button 
          @click="remove(toast.id)"
          class="flex-shrink-0 text-slate-300 hover:text-slate-900 transition-colors p-1"
        >
          <X class="w-5 h-5" />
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
