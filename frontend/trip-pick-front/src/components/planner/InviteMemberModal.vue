<script setup lang="ts">
import { ref, watch, computed } from "vue";
import { Search, UserPlus, Loader2, X, Trash2, Check, Users } from "lucide-vue-next";
import { searchUserByNickname, inviteMember, removeMember } from "../../api/planner";
import Modal from "../Modal.vue";
import ConfirmModal from "../ConfirmModal.vue";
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

// Confirm Modal State
const confirmState = ref({
  isOpen: false,
  title: '',
  message: '',
  onConfirm: () => {},
});

const openConfirm = (title: string, message: string, callback: () => void) => {
  confirmState.value = { isOpen: true, title, message, onConfirm: callback };
};

const handleConfirmAction = () => {
  confirmState.value.onConfirm();
  confirmState.value.isOpen = false;
};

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
  const query = searchQuery.value.trim();
  if (!query) return;
  
  isSearching.value = true;
  // 검색 중에도 기존 결과를 유지하여 깜빡임을 방지 (원할 경우에만 비우도록 수정 가능)
  hasSearched.value = false; 
  
  try {
    const { data } = await searchUserByNickname(query);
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

const handleRemoveMember = (member: any) => {
    openConfirm(
      "멤버 제외",
      `'${member.nickname}'님을 계획에서 제외하시겠습니까?`,
      async () => {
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
    );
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
        <p class="text-sm text-gray-600 mb-4 no-select">함께 여행을 계획할 친구의 닉네임을 검색하세요.</p>
        
        <!-- Search Input -->
        <div class="relative mb-8 group">
          <Search class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400 group-focus-within:text-slate-900 transition-colors" />
          <input
            v-model="searchQuery"
            @keyup.enter="handleSearch"
            type="text"
            placeholder="초대할 닉네임을 입력하세요"
            class="w-full pl-12 pr-28 h-14 bg-slate-50 border-2 border-slate-100 rounded-2xl focus:outline-none focus:bg-white focus:border-slate-900 focus:ring-8 focus:ring-sky-500/10 transition-all duration-300 font-bold text-slate-900 shadow-inner"
          />
          <button
            @click="handleSearch"
            :disabled="isSearching"
            class="absolute right-2 top-1/2 -translate-y-1/2 bg-slate-900 text-white w-24 h-10 rounded-xl text-sm font-black hover:bg-slate-800 disabled:opacity-30 transition-all flex items-center justify-center gap-2 shadow-lg shadow-slate-200 active:scale-95"
          >
            <Loader2 v-if="isSearching" class="w-4 h-4 animate-spin" />
            <span v-else>검색</span>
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
              
              <!-- 초대 버튼 세련되게 수정 -->
              <div class="flex items-center">
                <span v-if="isMe(user)" class="px-3 py-1 bg-slate-100 text-slate-400 text-[10px] font-black uppercase rounded-lg tracking-widest">You</span>
                
                <button
                  v-else
                  @click="handleInvite(user)"
                  :disabled="invitingUserId === user.id || !!getMemberStatus(user.id)"
                  class="h-9 px-4 rounded-xl text-xs font-black transition-all flex items-center justify-center shadow-sm active:scale-95 disabled:cursor-not-allowed"
                  :class="[
                    !getMemberStatus(user.id) 
                      ? 'bg-slate-900 text-white hover:bg-slate-800' 
                      : 'bg-emerald-50 text-emerald-600 border border-emerald-100'
                  ]"
                >
                  <Loader2 v-if="invitingUserId === user.id" class="w-3.5 h-3.5 animate-spin" />
                  
                  <template v-else>
                    <template v-if="getMemberStatus(user.id) === 'ACCEPTED'">
                      참여 중
                    </template>
                    <template v-else-if="getMemberStatus(user.id) === 'PENDING'">
                      초대됨
                    </template>
                    <template v-else>
                      초대하기
                    </template>
                  </template>
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="foundUsers.length === 0 && hasSearched && !isSearching" class="text-center py-8 text-gray-400">
          검색 결과가 없습니다.
        </div>
      </div>

      <hr v-if="myRole === 'OWNER'" class="my-6" />

      <!-- 현재 멤버 목록 -->
      <div class="space-y-4">
          <div class="flex items-center justify-between mb-2 no-select">
            <h3 class="text-lg font-black text-slate-900 tracking-tight">현재 참여 멤버</h3>
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">{{ props.members.length }} Members</span>
          </div>
          
          <div v-if="props.members.length > 0" class="space-y-3 max-h-60 overflow-y-auto pr-2 custom-scrollbar">
              <div v-for="member in props.members" :key="member.id" class="flex items-center justify-between bg-white p-3.5 rounded-2xl border border-slate-100 hover:shadow-md transition-all">
                  <div class="flex items-center gap-4">
                      <div class="w-12 h-12 rounded-full overflow-hidden bg-slate-50 flex-shrink-0 border-2 border-white shadow-sm">
                          <img v-if="member.profileImage" :src="member.profileImage" class="w-full h-full object-cover" />
                          <div v-else class="w-full h-full bg-gradient-to-br from-slate-100 to-slate-200 flex items-center justify-center text-slate-400 font-black text-xs">
                              {{ member.nickname.substring(0, 1) }}
                          </div>
                      </div>
                      <div class="flex flex-col">
                          <div class="flex items-center gap-2">
                            <div class="font-black text-slate-900 text-sm leading-none">{{ member.nickname }}</div>
                            <span v-if="member.status === 'PENDING'" class="text-[9px] bg-amber-50 text-amber-600 px-2 py-0.5 rounded-md font-black border border-amber-100 shadow-sm uppercase tracking-tighter">수락 대기</span>
                            <span v-else-if="member.status === 'ACCEPTED'" class="text-[9px] bg-emerald-50 text-emerald-600 px-2 py-0.5 rounded-md font-black border border-emerald-100 shadow-sm uppercase tracking-tighter">참여 중</span>
                          </div>
                          <div class="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-1.5">{{ member.role === 'OWNER' ? '방장' : '편집자' }}</div>
                      </div>
                  </div>
                  <button 
                    v-if="myRole === 'OWNER' && member.user_id !== userStore.currentUser.id"
                    @click="handleRemoveMember(member)"
                    class="w-9 h-9 flex items-center justify-center text-slate-300 hover:text-red-500 hover:bg-red-50 rounded-xl transition-all"
                    title="멤버 제외">
                      <Trash2 class="w-4 h-4" />
                  </button>
              </div>
          </div>
          <div v-else class="text-center py-12 bg-slate-50 rounded-3xl border border-dashed border-slate-200">
              <Users class="w-10 h-10 text-slate-200 mx-auto mb-3" />
              <p class="text-sm text-slate-400 font-bold">참여 중인 멤버가 없습니다.</p>
          </div>
      </div>
    </div>

    <!-- 멤버 삭제 확인 모달 -->
    <ConfirmModal 
      :isOpen="confirmState.isOpen"
      :title="confirmState.title"
      :message="confirmState.message"
      type="danger"
      @close="confirmState.isOpen = false"
      @confirm="handleConfirmAction"
    />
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