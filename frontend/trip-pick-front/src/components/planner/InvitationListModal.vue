<script setup lang="ts">
import { ref, onMounted } from "vue";
import { Bell, Check, X, Calendar, User, Loader2, RefreshCcw } from "lucide-vue-next";
import { getMyInvitations, respondInvitation } from "../../api/planner";
import Modal from "../Modal.vue";
import ConfirmModal from "../ConfirmModal.vue";
import { useRouter } from "vue-router";
import { useNotificationStore } from "../../stores/notification";

const props = defineProps<{
  isOpen: boolean;
}>();

const emit = defineEmits<{
  close: [];
  updated: [];
}>();

const router = useRouter();
const notificationStore = useNotificationStore();
const invitations = ref<any[]>([]);
const isLoading = ref(false);

// Confirm Modal State
const confirmState = ref({
  isOpen: false,
  title: "",
  message: "",
  planId: "" as string | number,
  onConfirm: () => {},
});

const openConfirm = (title: string, message: string, planId: string | number) => {
  confirmState.value = { 
    isOpen: true, 
    title, 
    message, 
    planId,
    onConfirm: () => {
      router.push(`/planner/${planId}`);
      emit('close');
    }
  };
};

const handleConfirmAction = () => {
  confirmState.value.onConfirm();
  confirmState.value.isOpen = false;
};

const fetchInvitations = async () => {
  isLoading.value = true;
  try {
    const { data } = await getMyInvitations();
    invitations.value = data;
  } catch (error) {
    console.error("초대 목록 조회 실패:", error);
  } finally {
    isLoading.value = false;
  }
};

const handleRespond = async (invite: any, status: "ACCEPTED" | "REJECTED") => {
  if (!invite) return;
  
  try {
    // 1. 서버 응답 처리
    await respondInvitation(invite.member_id, status);
    emit('updated'); // 부모의 알림 개수 등 갱신

    if (status === "REJECTED") {
      notificationStore.show("거절 완료", "초대를 거절했습니다.", "success");
      emit('close');
      return;
    }

    // 2. 수락 시 시나리오 작동
    notificationStore.show("수락 완료", "초대를 수락했습니다.", "success");
    
    // 즉시 이동 의사 묻기 (confirmState 사용)
    const title = invite.plan_title || "여행";
    const planId = invite.plan_id;
    
    confirmState.value = {
      isOpen: true,
      title: "페이지 이동",
      message: `'${title}' 여행 편집 페이지로 바로 이동하시겠습니까?`,
      planId: planId,
      onConfirm: () => {
        router.push(`/planner/${planId}`);
        emit('close');
        confirmState.value.isOpen = false;
      }
    };

  } catch (error) {
    console.error("초대 응답 실패:", error);
    notificationStore.show("오류", "처리에 실패했습니다.", "error");
  }
};

onMounted(() => {
  if (props.isOpen) fetchInvitations();
});

// Watch for modal opening
import { watch } from "vue";
watch(() => props.isOpen, (newVal) => {
  if (newVal) fetchInvitations();
});
</script>

<template>
  <Modal :isOpen="isOpen" title="받은 초대 알림" @close="$emit('close')">
    <template #headerAction>
      <button 
        @click="fetchInvitations" 
        :disabled="isLoading"
        class="flex items-center justify-center p-2 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-xl transition-all active:scale-95 disabled:opacity-50"
        title="새로고침"
      >
        <RefreshCcw class="w-5 h-5" :class="{'animate-spin text-blue-600': isLoading}" />
      </button>
    </template>

    <div class="p-4 min-h-[200px]">
      <div class="mb-6 no-select">
        <p class="text-sm font-bold text-slate-400">실시간으로 들어온 초대를 확인하세요.</p>
      </div>

      <div v-if="isLoading" class="flex justify-center py-10">
        <Loader2 class="w-8 h-8 animate-spin text-blue-600" />
      </div>
      
      <div v-else-if="invitations.length === 0" class="flex flex-col items-center justify-center py-10 text-gray-400">
        <Bell class="w-12 h-12 mb-3 opacity-20" />
        <p>받은 초대가 없습니다.</p>
      </div>

      <div v-else class="space-y-4">
        <div 
          v-for="invite in invitations" 
          :key="invite.member_id"
          class="bg-white border border-gray-100 rounded-2xl p-4 shadow-sm hover:shadow-md transition-all"
        >
          <div class="flex items-start justify-between gap-4">
            <div class="flex-1 min-w-0">
              <h4 class="font-bold text-gray-900 truncate mb-1">{{ invite.plan_title }}</h4>
              <div class="flex items-center gap-2 text-sm text-gray-500">
                <User class="w-3.5 h-3.5" />
                <span>{{ invite.inviter_nickname }}님의 초대</span>
              </div>
              <div class="flex items-center gap-2 text-xs text-gray-400 mt-2">
                <Calendar class="w-3.5 h-3.5" />
                <span>{{ new Date(invite.created_at).toLocaleDateString() }}</span>
              </div>
            </div>
            
            <div class="flex gap-2">
              <button 
                @click="handleRespond(invite, 'ACCEPTED')"
                class="w-10 h-10 bg-blue-50 text-blue-600 rounded-xl flex items-center justify-center hover:bg-blue-600 hover:text-white transition-all shadow-sm"
                title="수락"
              >
                <Check class="w-5 h-5" />
              </button>
              <button 
                @click="handleRespond(invite, 'REJECTED')"
                class="w-10 h-10 bg-red-50 text-red-600 rounded-xl flex items-center justify-center hover:bg-red-600 hover:text-white transition-all shadow-sm"
                title="거절"
              >
                <X class="w-5 h-5" />
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 이동 확인 모달 -->
    <ConfirmModal 
      :isOpen="confirmState.isOpen"
      :title="confirmState.title"
      :message="confirmState.message"
      @close="confirmState.isOpen = false"
      @confirm="handleConfirmAction"
    />
  </Modal>
</template>
