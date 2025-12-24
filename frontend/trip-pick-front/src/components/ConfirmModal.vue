<script setup lang="ts">
import Modal from './Modal.vue';
import { AlertCircle } from 'lucide-vue-next';

defineProps<{
  isOpen: boolean;
  title: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  type?: 'danger' | 'warning' | 'info';
}>();

const emit = defineEmits<{
  (e: 'close'): void;
  (e: 'confirm'): void;
}>();
</script>

<template>
  <Modal :isOpen="isOpen" @close="$emit('close')">
    <div class="p-6 text-center">
      <div class="mb-5 flex justify-center">
        <div class="p-3 rounded-full bg-gray-50">
          <AlertCircle class="w-10 h-10 text-gray-500" v-if="type === 'info' || !type" />
          <AlertCircle class="w-10 h-10 text-orange-500" v-if="type === 'warning'" />
          <AlertCircle class="w-10 h-10 text-red-500" v-if="type === 'danger'" />
        </div>
      </div>
      
      <h3 class="mb-2 text-xl font-bold text-gray-900">{{ title }}</h3>
      <p class="mb-8 text-gray-500">{{ message }}</p>
      
      <div class="flex gap-3">
        <button 
          @click="$emit('close')" 
          class="flex-1 px-5 py-3 text-sm font-bold text-gray-500 bg-gray-50 hover:bg-gray-100 rounded-xl transition-colors"
        >
          {{ cancelText || '취소' }}
        </button>
        <button 
          @click="$emit('confirm')" 
          class="flex-1 px-5 py-3 text-sm font-bold text-white rounded-xl transition-colors shadow-lg"
          :class="{
            'bg-gray-900 hover:bg-gray-800 shadow-gray-200': !type || type === 'info',
            'bg-orange-500 hover:bg-orange-600 shadow-orange-200': type === 'warning',
            'bg-red-500 hover:bg-red-600 shadow-red-200': type === 'danger'
          }"
        >
          {{ confirmText || '확인' }}
        </button>
      </div>
    </div>
  </Modal>
</template>
