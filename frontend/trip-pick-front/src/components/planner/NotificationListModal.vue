<script setup lang="ts">
import { ref, onMounted, watch, computed } from "vue";
import { 
  Bell, 
  Check, 
  X, 
  User, 
  Loader2, 
  MessageSquare, 
  Heart, 
  Info,
  ChevronRight,
  Mail,
  CheckCheck,
  Copy
} from "lucide-vue-next";
import { getNotifications, markAsRead, markAllAsRead } from "../../api/notification";
import { respondInvitation } from "../../api/planner";
import Modal from "../Modal.vue";
import { useNotificationStore } from "../../stores/notification";
import { useRouter } from "vue-router";

const props = defineProps<{
  isOpen: boolean;
}>();

const emit = defineEmits<{
  close: [];
  updated: [];
}>();

const router = useRouter();
const notificationStore = useNotificationStore();
const notifications = ref<any[]>([]);
const isLoading = ref(false);
const currentPage = ref(1);
const totalCount = ref(0);
const pageSize = 4;

const totalPages = computed(() => Math.ceil(totalCount.value / pageSize));

const fetchNotifications = async (page = 1) => {
  isLoading.value = true;
  try {
    const { data } = await getNotifications(page, pageSize);
    notifications.value = data.notifications.map((n: any) => ({ ...n, responseStatus: null }));
    totalCount.value = data.totalCount;
    currentPage.value = page;
  } catch (error) {
    console.error("알림 목록 조회 실패:", error);
  } finally {
    isLoading.value = false;
  }
};

const handleRespond = async (notification: any, status: "ACCEPTED" | "REJECTED") => {
  try {
    await respondInvitation(String(notification.relatedId), status);
    await markAsRead(notification.id);
    
    notification.isRead = true;
    notification.responseStatus = status;
    
    const message = status === "ACCEPTED" ? "초대를 수락했습니다." : "초대를 거절했습니다.";
    notificationStore.show(status === "ACCEPTED" ? "수락 완료" : "거절 완료", message, "success");
    
    emit('updated');
  } catch (error) {
    console.error("초대 응답 실패:", error);
    notificationStore.show("오류", "처리에 실패했습니다.", "error");
  }
};

const handleNotificationClick = async (notification: any) => {
  if (!notification.isRead) {
    notification.isRead = true;
    await markAsRead(notification.id);
  }
  
  if (notification.type === 'INVITE') return;

  if (notification.relatedUrl) {
    router.push(notification.relatedUrl);
    emit('close');
  }
};

const handleReadAll = async () => {
  try {
    notifications.value.forEach(n => n.isRead = true);
    await markAllAsRead();
  } catch (error) {
    console.error("전체 읽음 처리 실패:", error);
  }
};

const getTypeIcon = (type: string) => {
  switch (type) {
    case 'INVITE': return Mail;
    case 'COMMENT': return MessageSquare;
    case 'REPLY': return MessageSquare;
    case 'LIKE': return Heart;
    case 'COMMUNITY_LIKE': return Heart;
    case 'COMMUNITY_FORK': return Copy;
    case 'KICK': return Info;
    default: return Bell;
  }
};

const getTypeColor = (type: string) => {
  switch (type) {
    case 'INVITE': return 'text-blue-500 bg-blue-50';
    case 'COMMENT': return 'text-green-500 bg-green-50';
    case 'REPLY': return 'text-purple-500 bg-purple-50';
    case 'LIKE': return 'text-red-500 bg-red-50';
    case 'COMMUNITY_LIKE': return 'text-red-500 bg-red-50';
    case 'COMMUNITY_FORK': return 'text-indigo-500 bg-indigo-50';
    case 'KICK': return 'text-orange-500 bg-orange-50';
    default: return 'text-gray-500 bg-gray-50';
  }
};

const formatDate = (dateStr: string) => {
  const d = new Date(dateStr);
  const now = new Date();
  const diff = now.getTime() - d.getTime();
  
  if (diff < 60 * 1000) return "방금 전";
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / (60 * 1000))}분 전`;
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / (60 * 60 * 1000))}시간 전`;
  return d.toLocaleDateString();
};

const changePage = (page: number) => {
  if (page < 1 || page > totalPages.value) return;
  fetchNotifications(page);
}

watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    currentPage.value = 1;
    fetchNotifications(1);
  }
});

onMounted(() => {
  if (props.isOpen) {
    fetchNotifications(1);
  }
});
</script>

<template>
  <Modal :isOpen="isOpen" title="알림 센터" @close="$emit('close')">
    <template #default>
      <div class="p-4 min-h-[300px] flex flex-col h-[500px]">
        <div class="flex justify-between items-center mb-4 flex-shrink-0">
          <span class="text-sm font-bold text-gray-700">최근 알림</span>
          <button 
            v-if="notifications.some(n => !n.isRead)"
            @click="handleReadAll"
            class="text-xs font-bold text-blue-600 hover:bg-blue-50 px-2 py-1 rounded transition-colors flex items-center gap-1"
          >
            <CheckCheck class="w-3 h-3" /> 모두 읽음
          </button>
        </div>

        <div v-if="isLoading && notifications.length === 0" class="flex-1 flex justify-center items-center">
          <Loader2 class="w-8 h-8 animate-spin text-blue-600" />
        </div>
        
        <div v-else-if="notifications.length === 0" class="flex-1 flex flex-col items-center justify-center text-gray-400">
          <div class="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mb-4">
            <Bell class="w-8 h-8 opacity-30" />
          </div>
          <p class="text-sm">새로운 알림이 없습니다.</p>
        </div>

        <div v-else class="flex-1 overflow-y-auto pr-1 custom-scrollbar space-y-3">
          <div 
            v-for="noti in notifications" 
            :key="noti.id"
            @click="handleNotificationClick(noti)"
            class="group relative bg-white border rounded-2xl p-4 transition-all cursor-pointer hover:border-blue-300 hover:shadow-sm"
            :class="noti.isRead ? 'border-gray-100 opacity-60 hover:opacity-100' : 'border-blue-100 bg-blue-50/10'"
          >
            <div class="flex items-start gap-4">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center flex-shrink-0 shadow-sm" :class="getTypeColor(noti.type)">
                <component :is="getTypeIcon(noti.type)" class="w-5 h-5" />
              </div>

              <div class="flex-1 min-w-0">
                <div class="flex justify-between items-start mb-1">
                  <span class="text-[11px] font-bold text-gray-400">{{ formatDate(noti.createdAt) }}</span>
                  <div v-if="!noti.isRead" class="w-2 h-2 bg-blue-500 rounded-full animate-pulse"></div>
                </div>
                
                <p class="text-sm text-gray-800 leading-snug mb-2">
                  <span v-if="noti.senderNickname" class="font-bold text-gray-900">{{ noti.senderNickname }}</span>
                  <span v-if="noti.type === 'INVITE'">님이 </span>
                  <span class="text-gray-600">{{ noti.message }}</span>
                </p>

                <div v-if="noti.type === 'INVITE'" class="mt-3" @click.stop>
                  <div v-if="!noti.responseStatus && !noti.isRead" class="flex gap-2">
                    <button 
                      @click="handleRespond(noti, 'ACCEPTED')"
                      class="flex-1 bg-blue-600 text-white py-2 rounded-lg text-xs font-bold hover:bg-blue-700 transition-colors shadow-sm flex items-center justify-center gap-1"
                    >
                      <Check class="w-3.5 h-3.5" /> 수락
                    </button>
                    <button 
                      @click="handleRespond(noti, 'REJECTED')"
                      class="flex-1 bg-white border border-gray-200 text-gray-600 py-2 rounded-lg text-xs font-bold hover:bg-gray-50 transition-colors flex items-center justify-center gap-1"
                    >
                      <X class="w-3.5 h-3.5" /> 거절
                    </button>
                  </div>

                  <div v-else-if="noti.responseStatus === 'ACCEPTED'" class="w-full bg-blue-50 text-blue-600 py-2 rounded-lg text-xs font-bold text-center border border-blue-100 flex items-center justify-center gap-1">
                    <Check class="w-3.5 h-3.5" /> 초대를 수락했습니다.
                  </div>

                  <div v-else-if="noti.responseStatus === 'REJECTED'" class="w-full bg-gray-50 text-gray-500 py-2 rounded-lg text-xs font-bold text-center border border-gray-200 flex items-center justify-center gap-1">
                    <X class="w-3.5 h-3.5" /> 초대를 거절했습니다.
                  </div>
                  
                  <div v-else class="text-xs text-gray-400 font-medium mt-1">
                    응답이 완료된 초대입니다.
                  </div>
                </div>
              </div>
              
              <ChevronRight v-if="noti.relatedUrl && noti.type !== 'INVITE'" class="w-4 h-4 text-gray-300 self-center group-hover:text-blue-400 transition-colors" />
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div v-if="totalPages > 1" class="flex justify-center items-center mt-4">
          <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="px-3 py-1 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
            이전
          </button>
          <span class="mx-4 text-sm text-gray-700">
            {{ currentPage }} / {{ totalPages }}
          </span>
          <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="px-3 py-1 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
            다음
          </button>
        </div>
      </div>
    </template>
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