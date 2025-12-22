<script setup lang="ts">
import { X } from "lucide-vue-next";

defineProps<{
  isOpen: boolean;
  title?: string;
  description?: string;
  maxWidth?: string;
  zIndexClass?: string; // z-index 오버라이드용 Prop 추가
}>();

const emit = defineEmits<{
  (e: "close"): void;
}>();
</script>

<template>
  <Teleport to="body">
    <div
      v-if="isOpen"
      class="fixed inset-0 flex items-center justify-center bg-black/50 backdrop-blur-sm"
      :class="zIndexClass || 'z-[100]'" 
      @click.self="emit('close')"
    >
      <div
        class="bg-white rounded-lg shadow-xl w-full mx-4 overflow-hidden animate-in fade-in zoom-in duration-200"
        :class="maxWidth || 'max-w-md'"
      >
        <div class="p-6">
          <div class="flex items-center justify-between mb-4">
            <div>
              <h2 v-if="title" class="text-xl font-semibold">{{ title }}</h2>
              <p v-if="description" class="text-sm text-gray-500 mt-1">
                {{ description }}
              </p>
            </div>
            <button
              @click="emit('close')"
              class="text-gray-400 hover:text-gray-600 transition-colors"
            >
              <X class="w-5 h-5" />
            </button>
          </div>

          <slot></slot>
        </div>
      </div>
    </div>
  </Teleport>
</template>
