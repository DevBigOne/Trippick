<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 backdrop-blur-sm" @click.self="$emit('close')">
    <div class="bg-white rounded-2xl w-full max-w-2xl p-8 m-4 shadow-2xl transform transition-all">
      <div class="text-center">
        <h3 class="text-2xl font-bold text-gray-900 mb-4">🧙‍♂️ AI 여행 플래너 (Beta)</h3>
        <p class="text-gray-600 mb-8">
          준비 중인 기능입니다.<br/>
          곧 마법 같은 일정 생성 기능을 만나보실 수 있어요!
        </p>
        <button
          @click="$emit('close')"
          class="px-6 py-2 bg-gray-200 hover:bg-gray-300 text-gray-800 rounded-lg transition-colors"
        >
          닫기
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineEmits(['close', 'apply']);
</script>
