<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Search, UserPlus, Loader2, X } from "lucide-vue-next";
import { searchUserByUsername, inviteMember } from "../../api/planner";
import Modal from "../Modal.vue";
import { useNotificationStore } from "../../stores/notification";
import { useUserStore } from "../../stores/user";

const props = defineProps<{
  isOpen: boolean;
  planId: string;
}>();

const emit = defineEmits<{
  close: [];
}>();

const notificationStore = useNotificationStore();
const userStore = useUserStore();
const searchQuery = ref("");
const isSearching = ref(false);
const isInviting = ref(false);
const foundUser = ref<any>(null);

const isMe = computed(() => {
  return foundUser.value && foundUser.value.id === userStore.currentUser?.id;
});

const handleSearch = async () => {
  if (!searchQuery.value.trim()) return;
  
  isSearching.value = true;
  foundUser.value = null;
  
  try {
    const { data } = await searchUserByUsername(searchQuery.value);
    foundUser.value = data;
  } catch (error: any) {
    console.error("사용자 검색 실패:", error);
    notificationStore.show("검색 실패", "해당 아이디를 가진 사용자가 없습니다.", "error");
  } finally {
    isSearching.value = false;
  }
};

const handleInvite = async () => {
  if (!foundUser.value || !props.planId) return;
  
  isInviting.value = true;
  try {
    await inviteMember(props.planId, foundUser.value.id);
    notificationStore.show("초대 완료", `${foundUser.value.nickname}님께 초대장을 보냈습니다.`, "success");
    foundUser.value = null;
    searchQuery.value = "";
    emit('close');
  } catch (error: any) {
    console.error("초대 실패:", error);
    const message = error.response?.data?.message || "초대 중 오류가 발생했습니다.";
    notificationStore.show("초대 실패", message, "error");
  } finally {
    isInviting.value = false;
  }
};

import { watch } from "vue";
watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    searchQuery.value = "";
    foundUser.value = null;
    isSearching.value = false;
  }
});
</script>

<template>
  <Modal :isOpen="isOpen" title="멤버 초대" @close="$emit('close')">
    <div class="p-4">
      <p class="text-sm text-gray-600 mb-4">함께 여행을 계획할 친구의 아이디를 검색하세요.</p>
      
      <!-- Search Input -->
      <div class="relative mb-6">
        <input
          v-model="searchQuery"
          @keyup.enter="handleSearch"
          type="text"
          placeholder="사용자 아이디 입력"
          class="w-full pl-10 pr-24 h-12 border-2 border-gray-200 rounded-xl focus:outline-none focus:border-blue-400 transition-all"
        />
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
        <button
          @click="handleSearch"
          :disabled="isSearching"
          class="absolute right-2 top-1/2 -translate-y-1/2 bg-blue-600 text-white px-4 py-1.5 rounded-lg text-sm font-bold hover:bg-blue-700 disabled:opacity-50 transition-colors flex items-center gap-2"
        >
          <Loader2 v-if="isSearching" class="w-4 h-4 animate-spin" />
          검색
        </button>
      </div>

      <!-- Result Card -->
      <div v-if="foundUser" class="bg-gray-50 rounded-2xl p-4 border border-gray-100 animate-in fade-in slide-in-from-top-2 duration-300">
        <div class="flex items-center gap-4">
          <div class="w-14 h-14 rounded-full overflow-hidden bg-white shadow-sm border-2 border-white">
            <img v-if="foundUser.profileImage" :src="foundUser.profileImage" class="w-full h-full object-cover" />
            <div v-else class="w-full h-full bg-gradient-to-br from-blue-100 to-purple-100 flex items-center justify-center text-blue-600 font-bold">
              {{ foundUser.username.substring(0, 2) }}
            </div>
          </div>
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2">
              <div class="font-bold text-gray-900 truncate">{{ foundUser.nickname }}</div>
              <span v-if="isMe" class="bg-gray-100 text-gray-500 text-[10px] px-1.5 py-0.5 rounded font-bold uppercase">Me</span>
            </div>
            <div class="text-sm text-gray-500 truncate">@{{ foundUser.username }}</div>
          </div>
          <button
            @click="handleInvite"
            :disabled="isInviting || isMe"
            class="bg-blue-50 text-blue-600 hover:bg-blue-600 hover:text-white px-4 py-2 rounded-xl text-sm font-bold transition-all flex items-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <UserPlus v-if="!isInviting" class="w-4 h-4" />
            <Loader2 v-else class="w-4 h-4 animate-spin" />
            {{ isMe ? '초대 불가' : '초대' }}
          </button>
        </div>
      </div>
      
      <div v-if="!foundUser && !isSearching && searchQuery" class="text-center py-8 text-gray-400">
        검색 결과가 없습니다.
      </div>
    </div>
  </Modal>
</template>
