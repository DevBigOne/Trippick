<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Search, UserPlus, Loader2, X, Trash2, Check } from "lucide-vue-next";
import { searchUserByNickname, inviteMember, removeMember } from "../../api/planner";
import Modal from "../Modal.vue";
import { useNotificationStore } from "../../stores/notification";
import { useUserStore } from "../../stores/user";

const props = defineProps<{
  isOpen: boolean;
  planId: string;
  members: any[];
  myRole: string | null;
}>();

const emit = defineEmits<{
  close: [];
  'member-removed': [];
  'member-invited': [];
}>();

const modalTitle = computed(() => {
    return props.myRole === 'OWNER' ? '멤버 관리' : '멤버 목록';
});

const notificationStore = useNotificationStore();
const userStore = useUserStore();

// 초대 기능 상태
const searchQuery = ref("");
const isSearching = ref(false);
const invitingUserId = ref<number | null>(null);
const foundUsers = ref<any[]>([]);
const hasSearched = ref(false);

const isMe = (user: any) => {
  return user.id === userStore.currentUser?.id;
};

const myRole = computed(() => {
  if (!userStore.currentUser || !props.members) return null;
  const me = props.members.find(m => m.user_id === userStore.currentUser.id);
  return me ? me.role : null;
});

const getMemberStatus = (userId: number) => {
  if (!props.members) return null;
  const member = props.members.find(m => m.user_id === userId);
  return member ? member.status : null; 
};

const handleSearch = async () => {
  if (!searchQuery.value.trim()) return;
  
  isSearching.value = true;
  foundUsers.value = [];
  hasSearched.value = false;
  
  try {
    const { data } = await searchUserByNickname(searchQuery.value);
    foundUsers.value = data;
    hasSearched.value = true;
  } catch (error: any) {
    console.error("사용자 검색 실패:", error);
    notificationStore.show("검색 실패", "오류가 발생했습니다.", "error");
  } finally {
    isSearching.value = false;
  }
};

const handleInvite = async (user: any) => {
  if (!user || !props.planId) return;
  
  invitingUserId.value = user.id;
  try {
    await inviteMember(props.planId, user.id);
    notificationStore.show("초대 완료", `${user.nickname}님께 초대장을 보냈습니다.`, "success");
    emit('member-invited');
  } catch (error: any) {
    console.error("초대 실패:", error);
    const message = error.response?.data?.message || "초대 중 오류가 발생했습니다.";
    notificationStore.show("초대 실패", message, "error");
  } finally {
    invitingUserId.value = null;
  }
};

const handleRemoveMember = async (member: any) => {
    if (!confirm(`'${member.nickname}'님을 계획에서 제외하시겠습니까?`)) {
        return;
    }
    try {
        await removeMember(props.planId, member.user_id);
        notificationStore.show("성공", `'${member.nickname}'님을 제외했습니다.`, "success");
        emit('member-removed');
    } catch (error: any) {
        console.error("멤버 삭제 실패:", error);
        const message = error.response?.data?.message || "멤버 삭제 중 오류가 발생했습니다.";
        notificationStore.show("삭제 실패", message, "error");
    }
}


watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    searchQuery.value = "";
    foundUsers.value = [];
    isSearching.value = false;
    hasSearched.value = false;
    invitingUserId.value = null;
  }
});
</script>

<template>
  <Modal :isOpen="isOpen" :title="modalTitle" @close="$emit('close')">
    <div class="p-4">
      <!-- 초대 섹션 (소유자에게만 보임) -->
      <div v-if="myRole === 'OWNER'">
        <p class="text-sm text-gray-600 mb-4">함께 여행을 계획할 친구의 닉네임을 검색하세요.</p>
        
        <!-- Search Input -->
        <div class="relative mb-6">
          <input
            v-model="searchQuery"
            @keyup.enter="handleSearch"
            type="text"
            placeholder="사용자 닉네임 입력"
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

        <!-- Result List -->
        <div v-if="foundUsers.length > 0" class="space-y-3 max-h-60 overflow-y-auto mb-6 pr-1 custom-scrollbar">
          <div v-for="user in foundUsers" :key="user.id" class="bg-gray-50 rounded-2xl p-3 border border-gray-100 animate-in fade-in slide-in-from-top-2 duration-300">
            <div class="flex items-center gap-4">
              <div class="w-12 h-12 rounded-full overflow-hidden bg-white shadow-sm border-2 border-white flex-shrink-0">
                <img v-if="user.profileImage" :src="user.profileImage" class="w-full h-full object-cover" />
                <div v-else class="w-full h-full bg-gradient-to-br from-blue-100 to-purple-100 flex items-center justify-center text-blue-600 font-bold text-sm">
                  {{ user.nickname.substring(0, 2) }}
                </div>
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2">
                  <div class="font-bold text-gray-900 truncate">{{ user.nickname }}</div>
                  <span v-if="isMe(user)" class="bg-gray-100 text-gray-500 text-[10px] px-1.5 py-0.5 rounded font-bold uppercase">Me</span>
                </div>
                <div class="text-xs text-gray-500 truncate">@{{ user.username }}</div>
              </div>
              
              <!-- 초대 버튼 -->
              <button
                @click="handleInvite(user)"
                :disabled="invitingUserId === user.id || isMe(user) || !!getMemberStatus(user.id)"
                class="px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1 disabled:opacity-50 disabled:cursor-not-allowed whitespace-nowrap"
                :class="getMemberStatus(user.id) ? 'bg-gray-100 text-gray-500' : 'bg-blue-50 text-blue-600 hover:bg-blue-600 hover:text-white'"
              >
                <Loader2 v-if="invitingUserId === user.id" class="w-3.5 h-3.5 animate-spin" />
                
                <span v-else-if="isMe(user)">본인</span>
                
                <span v-else-if="getMemberStatus(user.id) === 'ACCEPTED'" class="flex items-center gap-1">
                    <Check class="w-3.5 h-3.5" /> 참여중
                </span>
                
                <span v-else-if="getMemberStatus(user.id) === 'PENDING'" class="flex items-center gap-1">
                    <Check class="w-3.5 h-3.5" /> 초대됨
                </span>
                
                <span v-else class="flex items-center gap-1">
                    <UserPlus class="w-3.5 h-3.5" /> 초대
                </span>
              </button>
            </div>
          </div>
        </div>
        
        <div v-if="foundUsers.length === 0 && hasSearched && !isSearching" class="text-center py-8 text-gray-400">
          검색 결과가 없습니다.
        </div>
      </div>

      <hr v-if="myRole === 'OWNER'" class="my-6" />

      <!-- 현재 멤버 목록 -->
      <div>
          <h3 v-if="myRole === 'OWNER'" class="text-lg font-bold text-gray-800 mb-4">현재 멤버</h3>
          <div v-if="props.members.length > 0" class="space-y-3 max-h-60 overflow-y-auto pr-2 custom-scrollbar">
              <div v-for="member in props.members" :key="member.id" class="flex items-center justify-between bg-white p-3 rounded-lg border">
                  <div class="flex items-center gap-3">
                      <div class="w-10 h-10 rounded-full overflow-hidden bg-gray-100 flex-shrink-0">
                          <img v-if="member.profileImage" :src="member.profileImage" class="w-full h-full object-cover" />
                          <div v-else class="w-full h-full flex items-center justify-center text-gray-500 font-bold text-xs">
                              {{ member.nickname.substring(0, 2) }}
                          </div>
                      </div>
                      <div>
                          <div class="flex items-center gap-2">
                            <div class="font-semibold text-gray-800 text-sm">{{ member.nickname }}</div>
                            <span v-if="member.status === 'PENDING'" class="text-[10px] bg-orange-100 text-orange-600 px-1.5 py-0.5 rounded font-bold">대기 중</span>
                          </div>
                          <div class="text-xs text-gray-500 uppercase">{{ member.role }}</div>
                      </div>
                  </div>
                  <button 
                    v-if="myRole === 'OWNER' && member.user_id !== userStore.currentUser.id"
                    @click="handleRemoveMember(member)"
                    class="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-full transition-colors"
                    title="멤버 삭제">
                      <Trash2 class="w-4 h-4" />
                  </button>
              </div>
          </div>
          <div v-else class="text-center py-4 text-gray-400 text-sm">
              초대된 멤버가 없습니다.
          </div>
      </div>
    </div>
  </Modal>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #e5e7eb;
  border-radius: 20px;
}
</style>