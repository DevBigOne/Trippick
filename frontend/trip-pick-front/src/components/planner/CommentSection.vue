<script setup lang="ts">
import { ref, onMounted, nextTick } from "vue";
import { 
  MessageCircle, Send, Heart, Trash2, Reply, Loader2, User as UserIcon, Siren
} from "lucide-vue-next";
import { getComments, createComment, deleteComment, toggleCommentLike } from "../../api/comment";
import { useUserStore } from "../../stores/user";
import { useNotificationStore } from "../../stores/notification";
import ReportModal from "../ReportModal.vue";
import ConfirmModal from "@/components/ConfirmModal.vue";

const props = defineProps<{
  planId: string;
}>();

const userStore = useUserStore();
const notificationStore = useNotificationStore();

const comments = ref<any[]>([]);
const isLoading = ref(false);
const commentInput = ref("");
const replyInputs = ref<Record<number, string>>({});
const activeReplyId = ref<number | null>(null);

// Confirm Modal State
const confirmState = ref({
  isOpen: false,
  title: "",
  message: "",
  type: "info" as "info" | "warning" | "danger",
  onConfirm: () => {},
});

const openConfirm = (
  title: string,
  message: string,
  type: "info" | "warning" | "danger",
  callback: () => void
) => {
  confirmState.value = {
    isOpen: true,
    title,
    message,
    type,
    onConfirm: callback,
  };
};

const handleConfirmAction = () => {
  confirmState.value.onConfirm();
  confirmState.value.isOpen = false;
};

// 신고 모달 상태
const isReportModalOpen = ref(false);
const reportTargetType = ref<"PLAN" | "COMMENT">("COMMENT");
const reportTargetId = ref<number | string>(0);

const fetchComments = async () => {
  isLoading.value = true;
  try {
    const { data } = await getComments(props.planId);
    comments.value = data;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};

const handleCreateComment = async (parentId: number | null = null) => {
  const content = parentId ? replyInputs.value[parentId] : commentInput.value;
  if (!content?.trim()) return;
  if (!userStore.isLoggedIn) {
    notificationStore.show("로그인 필요", "댓글을 작성하려면 로그인이 필요합니다.", "error");
    return;
  }
  try {
    await createComment(props.planId, content, parentId);
    if (parentId) { replyInputs.value[parentId] = ""; activeReplyId.value = null; }
    else { commentInput.value = ""; }
    fetchComments();
  } catch (error) {
    notificationStore.show("작성 실패", "오류가 발생했습니다.", "error");
  }
};

const handleDeleteComment = async (commentId: number) => {
  openConfirm(
    "댓글 삭제",
    "정말 이 댓글을 삭제하시겠습니까?",
    "danger",
    async () => {
      try {
        await deleteComment(commentId);
        notificationStore.show("삭제 성공", "댓글이 삭제되었습니다.", "success");
        fetchComments();
      } catch (error) {
        notificationStore.show("삭제 실패", "오류가 발생했습니다.", "error");
      }
    }
  );
};

const handleToggleLike = async (commentId: number) => {
  if (!userStore.isLoggedIn) {
    notificationStore.show("로그인 필요", "로그인이 필요합니다.", "error");
    return;
  }
  try { await toggleCommentLike(commentId); fetchComments(); } catch (error) { console.error(error); }
};

const toggleReplyInput = async (commentId: number, mentionNickname?: string) => {
  if (activeReplyId.value === commentId && !mentionNickname) { activeReplyId.value = null; } 
  else {
    activeReplyId.value = commentId;
    if (mentionNickname) {
      const currentInput = replyInputs.value[commentId] || "";
      if (!currentInput.includes(`@${mentionNickname}`)) replyInputs.value[commentId] = `@${mentionNickname} ` + currentInput;
    } else if (!replyInputs.value[commentId]) {
      replyInputs.value[commentId] = "";
    }
    await nextTick();
    const inputEl = document.getElementById(`reply-input-${commentId}`);
    if (inputEl) inputEl.focus();
  }
};

const openReport = (commentId: number) => {
  reportTargetType.value = "COMMENT";
  reportTargetId.value = commentId;
  isReportModalOpen.value = true;
};

const formatDate = (dateStr: string) => {
  const d = new Date(dateStr);
  return d.toLocaleString("ko-KR", { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
};

onMounted(() => { fetchComments(); });
</script>

<template>
  <div class="bg-white rounded-[2.5rem] shadow-sm overflow-hidden border border-slate-100">
    <div class="p-10 border-b border-slate-50 flex items-center gap-3">
      <div class="p-3 bg-blue-50 rounded-2xl text-blue-600"><MessageCircle class="w-6 h-6" /></div>
      <h3 class="text-2xl font-black text-slate-900 tracking-tighter">의견 나누기</h3>
    </div>

    <!-- 댓글 입력 -->
    <div class="p-10 bg-slate-50/50">
      <div class="flex gap-6">
        <div class="w-12 h-12 rounded-2xl bg-white shadow-sm flex items-center justify-center flex-shrink-0 overflow-hidden border border-slate-100">
          <img v-if="userStore.currentUser?.profileImage" :src="userStore.currentUser.profileImage" class="w-full h-full object-cover" />
          <UserIcon v-else class="w-6 h-6 text-slate-300" />
        </div>
        <div class="flex-1 relative">
          <textarea v-model="commentInput" placeholder="이 여행 계획에 대한 당신의 생각을 들려주세요." class="w-full border border-slate-100 bg-white rounded-2xl p-6 pr-16 focus:outline-none focus:ring-4 focus:ring-blue-500/10 focus:border-blue-400 transition-all resize-none min-h-[120px] font-medium text-slate-700 shadow-inner"></textarea>
          <button @click="handleCreateComment()" :disabled="!commentInput.trim()" class="absolute bottom-4 right-4 p-3 bg-slate-900 text-white rounded-xl hover:bg-slate-800 disabled:opacity-30 transition-all shadow-xl active:scale-95"><Send class="w-5 h-5" /></button>
        </div>
      </div>
    </div>

    <!-- 댓글 목록 -->
    <div class="p-10 space-y-10">
      <div v-if="isLoading" class="flex justify-center py-20"><Loader2 class="w-10 h-10 animate-spin text-blue-600" /></div>
      <div v-else-if="comments.length === 0" class="text-center py-20 bg-slate-50/50 rounded-3xl border border-dashed border-slate-200"><p class="text-slate-400 font-bold">아직 댓글이 없습니다. 첫 번째 대화를 시작해보세요!</p></div>
      <div v-else class="space-y-10">
        <div v-for="comment in comments" :key="comment.id" class="space-y-6">
          <div class="flex gap-5 group">
            <div class="w-12 h-12 rounded-2xl overflow-hidden bg-slate-100 flex-shrink-0 border border-slate-50 shadow-sm">
              <img v-if="comment.profileImage" :src="comment.profileImage" class="w-full h-full object-cover" />
              <div v-else class="w-full h-full flex items-center justify-center text-slate-300"><UserIcon class="w-6 h-6" /></div>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center justify-between mb-2">
                <div class="flex items-center gap-2"><span class="font-black text-slate-900">{{ comment.nickname }}</span><span class="text-[10px] font-bold text-slate-300 uppercase tracking-widest">{{ formatDate(comment.createdAt) }}</span></div>
                <div class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                  <button @click="openReport(comment.id)" class="p-2 text-slate-300 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all" title="신고"><Siren class="w-4 h-4" /></button>
                  <button v-if="String(userStore.currentUser?.id) === String(comment.userId)" @click="handleDeleteComment(comment.id)" class="p-2 text-slate-300 hover:text-slate-900 hover:bg-slate-50 rounded-lg transition-all" title="삭제"><Trash2 class="w-4 h-4" /></button>
                </div>
              </div>
              <p class="text-slate-600 leading-relaxed font-medium mb-4 whitespace-pre-wrap">{{ comment.content }}</p>
              
              <div class="flex items-center gap-6">
                <button @click="handleToggleLike(comment.id)" class="flex items-center gap-1.5 text-xs font-black transition-colors" :class="comment.isLiked ? 'text-red-500' : 'text-slate-400 hover:text-red-500'"><Heart class="w-4 h-4" :class="{'fill-current': comment.isLiked}" /><span>{{ comment.likeCount }}</span></button>
                <button @click="toggleReplyInput(comment.id)" class="flex items-center gap-1.5 text-xs font-black text-slate-400 hover:text-blue-600 transition-colors uppercase tracking-widest"><Reply class="w-4 h-4" /><span>Reply</span></button>
              </div>

              <!-- 대댓글 입력 -->
              <div v-if="activeReplyId === comment.id" class="mt-6 flex gap-4 animate-in slide-in-from-top-2 duration-200">
                <div class="flex-1 relative">
                  <input :id="'reply-input-' + comment.id" v-model="replyInputs[comment.id]" placeholder="답글을 남겨주세요..." class="w-full bg-slate-50 border border-slate-100 rounded-xl py-3 px-5 pr-12 focus:outline-none focus:ring-4 focus:ring-blue-500/10 focus:bg-white font-bold text-slate-900 shadow-inner" @keyup.enter="handleCreateComment(comment.id)" />
                  <button @click="handleCreateComment(comment.id)" class="absolute right-3 top-1/2 -translate-y-1/2 text-blue-600 hover:text-blue-800"><Send class="w-4 h-4" /></button>
                </div>
              </div>

              <!-- 대댓글 목록 -->
              <div v-if="comment.replies && comment.replies.length > 0" class="mt-8 space-y-6 border-l-2 border-slate-100 pl-8">
                <div v-for="reply in comment.replies" :key="reply.id" class="flex gap-4 group/reply">
                  <div class="w-10 h-10 rounded-xl overflow-hidden bg-slate-50 flex-shrink-0 border border-slate-100 shadow-sm">
                    <img v-if="reply.profileImage" :src="reply.profileImage" class="w-full h-full object-cover" />
                    <UserIcon v-else class="w-5 h-5 text-slate-300 m-2.5" />
                  </div>
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center justify-between mb-1">
                      <div class="flex items-center gap-2"><span class="font-black text-slate-900 text-sm">{{ reply.nickname }}</span><span class="text-[9px] font-bold text-slate-300 uppercase tracking-widest">{{ formatDate(reply.createdAt) }}</span></div>
                      <div class="flex items-center gap-1 opacity-0 group-hover/reply:opacity-100 transition-opacity">
                        <button @click="openReport(reply.id)" class="p-1.5 text-slate-300 hover:text-red-500 hover:bg-red-50 rounded-md transition-all"><Siren class="w-3.5 h-3.5" /></button>
                        <button v-if="String(userStore.currentUser?.id) === String(reply.userId)" @click="handleDeleteComment(reply.id)" class="p-1.5 text-slate-300 hover:text-slate-900 hover:bg-slate-50 rounded-md transition-all"><Trash2 class="w-3.5 h-3.5" /></button>
                      </div>
                    </div>
                    <p class="text-sm text-slate-600 leading-relaxed font-medium mb-3">
                        <span v-if="reply.content.startsWith('@')" class="text-blue-600 font-black mr-1">{{ reply.content.split(' ')[0] }}</span>
                        <span>{{ reply.content.startsWith('@') ? reply.content.substring(reply.content.indexOf(' ') + 1) : reply.content }}</span>
                    </p>
                    <div class="flex items-center gap-5">
                        <button @click="handleToggleLike(reply.id)" class="flex items-center gap-1 text-[11px] font-black transition-colors" :class="reply.isLiked ? 'text-red-500' : 'text-slate-400 hover:text-red-500'"><Heart class="w-3.5 h-3.5" :class="{'fill-current': reply.isLiked}" /><span>{{ reply.likeCount }}</span></button>
                        <button @click="toggleReplyInput(comment.id, reply.nickname)" class="flex items-center gap-1 text-[11px] font-black text-slate-400 hover:text-blue-600 transition-colors uppercase tracking-widest"><Reply class="w-3.5 h-3.5" /><span>Reply</span></button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 신고 모달 -->
    <ReportModal :isOpen="isReportModalOpen" :targetType="reportTargetType" :targetId="reportTargetId" @close="isReportModalOpen = false" />
    
    <!-- 삭제 확인 모달 -->
    <ConfirmModal 
      :isOpen="confirmState.isOpen" 
      :title="confirmState.title" 
      :message="confirmState.message" 
      :type="confirmState.type" 
      @close="confirmState.isOpen = false" 
      @confirm="handleConfirmAction" 
    />
  </div>
</template>

<style scoped>
textarea { font-family: inherit; }
.scrollbar-hide::-webkit-scrollbar { display: none; }
</style>
