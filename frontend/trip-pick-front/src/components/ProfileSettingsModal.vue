<script setup lang="ts">
import { ref, watch } from 'vue';
import { useUserStore } from '@/stores/user';
import { useNotificationStore } from '@/stores/notification';
import Modal from './Modal.vue';
import { User, Image } from 'lucide-vue-next';
import { updateMyProfile } from '@/utils/api';

const props = defineProps({
  isOpen: {
    type: Boolean,
    required: true,
  },
});

const emit = defineEmits(['close', 'profile-updated']);

const userStore = useUserStore();
const notificationStore = useNotificationStore();

const nickname = ref('');
const profileImage = ref('');

// Watch for the modal opening and pre-fill the form with current user data
watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    nickname.value = userStore.currentUser?.nickname || '';
    profileImage.value = userStore.currentUser?.profileImage || '';
  }
});

const handleSave = async () => {
  try {
    await updateMyProfile({ nickname: nickname.value, profileImage: profileImage.value });
    notificationStore.show('성공', '프로필이 성공적으로 업데이트되었습니다.');
    
    // This fetchUser might not exist depending on the exact state we are reverting to.
    // However, it is necessary to refresh the user info. Let's assume it exists.
    if (userStore.fetchUser) {
      await userStore.fetchUser();
    }
    
    emit('profile-updated');
    emit('close');
  } catch (error: any) {
    console.error('Failed to update profile:', error);
    notificationStore.show('오류', error.message || '프로필 업데이트에 실패했습니다.');
  }
};

const handleClose = () => {
  emit('close');
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose">
    <div class="text-center mb-6">
      <h2 class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
        프로필 설정
      </h2>
      <p class="text-gray-500 mt-2">닉네임과 프로필 이미지를 변경할 수 있습니다.</p>
    </div>

    <form @submit.prevent="handleSave" class="space-y-4">
      <div class="space-y-2">
        <label for="nickname" class="text-sm font-medium text-gray-700">닉네임</label>
        <div class="relative">
          <User class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            id="nickname"
            type="text"
            placeholder="새 닉네임을 입력하세요"
            v-model="nickname"
            class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
            required
          />
        </div>
      </div>

      <div class="space-y-2">
        <label for="profileImage" class="text-sm font-medium text-gray-700">프로필 이미지 URL</label>
        <div class="relative">
          <Image class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            id="profileImage"
            type="text"
            placeholder="이미지 URL을 입력하세요"
            v-model="profileImage"
            class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
          />
        </div>
      </div>

      <div class="pt-4 flex gap-3">
        <button
          type="button"
          @click="handleClose"
          class="w-full py-2 bg-gray-200 text-gray-800 rounded-md hover:bg-gray-300 transition-all font-medium"
        >
          취소
        </button>
        <button
          type="submit"
          class="w-full py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all font-medium"
        >
          저장
        </button>
      </div>
    </form>
  </Modal>
</template>