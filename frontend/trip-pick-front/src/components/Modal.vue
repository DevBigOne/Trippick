<script setup lang="ts">
import { watch, onUnmounted } from "vue";
import { X } from "lucide-vue-next";

const props = defineProps<{
  isOpen: boolean;
  title?: string;
  description?: string;
  maxWidth?: string;
  zIndexClass?: string;
  preventBackdropClose?: boolean; // 배경 클릭 닫기 방지 옵션
}>();

const emit = defineEmits<{
  (e: "close"): void;
}>();

const handleBackdropClick = () => {
  if (!props.preventBackdropClose) {
    emit("close");
  }
};

// 전역 변수로 열린 모달 개수 관리
const getOpenModalCount = () => {
  return document.querySelectorAll('.fixed.inset-0.flex.items-center').length;
};

// 모달이 열려 있을 때 배경 스크롤 방지
watch(
  () => props.isOpen,
  (isOpen) => {
    if (isOpen) {
      document.documentElement.style.overflow = "hidden";
      document.body.style.overflow = "hidden";
    } else {
      // 약간의 지연을 주어 다른 모달이 닫히는 시점과 겹치지 않게 함
      setTimeout(() => {
        if (getOpenModalCount() === 0) {
          document.documentElement.style.overflow = "";
          document.body.style.overflow = "";
        }
      }, 10);
    }
  },
  { immediate: true }
);

// 컴포넌트가 언마운트될 때 스크롤 복구
onUnmounted(() => {
  if (getOpenModalCount() === 0) {
    document.documentElement.style.overflow = "";
    document.body.style.overflow = "";
  }
});
</script>

<template>
  <Teleport to="body">
    <div
      v-if="isOpen"
      class="fixed inset-0 flex items-center justify-center bg-black/50 backdrop-blur-sm"
      :class="zIndexClass || 'z-[100]'" 
      @click.self="handleBackdropClick"
    >
      <div
        class="bg-white rounded-lg shadow-xl w-full mx-4 overflow-hidden animate-in fade-in zoom-in duration-200"
        :class="maxWidth || 'max-w-md'"
      >
        <div class="p-6">
          <div class="flex items-center justify-between mb-4">
            <div>
              <h2 v-if="title" class="text-2xl font-black text-slate-900 tracking-tight">{{ title }}</h2>
              <p v-if="description" class="text-sm text-gray-500 mt-1">
                {{ description }}
              </p>
            </div>
            <button
              @click="emit('close')"
              class="text-gray-400 hover:text-gray-600 transition-colors p-1"
            >
              <X class="w-6 h-6" />
            </button>
          </div>

          <div class="absolute right-16 top-6 flex items-center gap-2">
            <slot name="headerAction"></slot>
          </div>

          <slot></slot>
        </div>
      </div>
    </div>
  </Teleport>
</template>
