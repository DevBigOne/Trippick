<script setup lang="ts">
import Modal from "./Modal.vue";
import { AlertCircle, CheckCircle } from "lucide-vue-next";

defineProps<{
  isOpen: boolean;
  title: string;
  message: string;
}>();

const emit = defineEmits<{
  (e: "close"): void;
}>();
</script>

<template>
  <Modal :isOpen="isOpen" @close="$emit('close')" zIndexClass="z-[200]">
    <div class="text-center">
      <div class="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-blue-100">
        <CheckCircle class="h-6 w-6 text-blue-600" />
      </div>
      <h3 class="mt-3 text-lg leading-6 font-medium text-gray-900">
        {{ title }}
      </h3>
      <div class="mt-2 px-7 py-3">
        <p class="text-sm text-gray-500">
          {{ message }}
        </p>
      </div>
      <div class="mt-4">
        <button
          type="button"
          @click="$emit('close')"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          확인
        </button>
      </div>
    </div>
  </Modal>
</template>
