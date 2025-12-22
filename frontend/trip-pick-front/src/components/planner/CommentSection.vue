<script setup lang="ts">
import { ref, onMounted, nextTick } from "vue";
import { 
  MessageCircle, 
  Send, 
  Heart, 
  Trash2, 
  Reply, 
  Loader2, 
  User as UserIcon
} from "lucide-vue-next";
import { getComments, createComment, deleteComment, toggleCommentLike } from "../../api/comment";
import { useUserStore } from "../../stores/user";
import { useNotificationStore } from "../../stores/notification";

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

const fetchComments = async () => {
  isLoading.value = true;
  try {
    const { data } = await getComments(props.planId);
    comments.value = data;
  } catch (error) {
    console.error("댓글 로드 실패:", error);
  } finally {
    isLoading.value = false;
  }
};

const handleCreateComment = async (parentId: number | null = null) => {
  const content = parentId ? replyInputs.value[parentId] : commentInput.value;
  if (!content?.trim()) return;

  if (!userStore.isLoggedIn) {
    notificationStore.show("로그인 필요", "댓글을 작성하려면 로그인이 필요합니다.", "error");
    return;
  }

  try {
    // parentId가 있으면 그것을 보냄 (백엔드에서 2depth 제한 로직 처리)
    await createComment(props.planId, content, parentId);
    
    if (parentId) {
      replyInputs.value[parentId] = "";
      activeReplyId.value = null;
    } else {
      commentInput.value = "";
    }
    fetchComments();
  } catch (error) {
    console.error("댓글 작성 실패:", error);
    notificationStore.show("작성 실패", "댓글 작성 중 오류가 발생했습니다.", "error");
  }
};

const handleDeleteComment = async (commentId: number) => {
  if (!confirm("정말 이 댓글을 삭제하시겠습니까?")) return;

  try {
    await deleteComment(commentId);
    fetchComments();
  } catch (error) {
    console.error("댓글 삭제 실패:", error);
    notificationStore.show("삭제 실패", "댓글 삭제 중 오류가 발생했습니다.", "error");
  }
};

const handleToggleLike = async (commentId: number) => {
  if (!userStore.isLoggedIn) {
    notificationStore.show("로그인 필요", "좋아요를 누르려면 로그인이 필요합니다.", "error");
    return;
  }

  try {
    await toggleCommentLike(commentId);
    fetchComments();
  } catch (error) {
    console.error("좋아요 토글 실패:", error);
  }
};

const toggleReplyInput = async (commentId: number, mentionNickname?: string) => {
  if (activeReplyId.value === commentId && !mentionNickname) {
    activeReplyId.value = null;
  } else {
    activeReplyId.value = commentId;
    if (mentionNickname) {
      // 이미 @멘션이 있는지 확인 후 추가
      const currentInput = replyInputs.value[commentId] || "";
      if (!currentInput.includes(`@${mentionNickname}`)) {
        replyInputs.value[commentId] = `@${mentionNickname} ` + currentInput;
      }
    } else if (!replyInputs.value[commentId]) {
      replyInputs.value[commentId] = "";
    }
    
    await nextTick();
    const inputEl = document.getElementById(`reply-input-${commentId}`);
    if (inputEl) inputEl.focus();
  }
};

const formatDate = (dateStr: string) => {
  const d = new Date(dateStr);
  return d.toLocaleString("ko-KR", { 
    month: 'short', 
    day: 'numeric', 
    hour: '2-digit', 
    minute: '2-digit' 
  });
};

onMounted(() => {
  fetchComments();
});
</script>

<template>
  <div class="bg-white rounded-xl shadow-lg overflow-hidden border border-gray-100">
    <div class="p-6 border-b border-gray-50 flex items-center gap-2">
      <MessageCircle class="w-5 h-5 text-blue-600" />
      <h3 class="text-xl font-bold text-gray-900">댓글</h3>
    </div>

    <!-- 댓글 입력 -->
    <div class="p-6 bg-gray-50/50">
      <div class="flex gap-4">
        <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center flex-shrink-0 overflow-hidden">
          <img v-if="userStore.currentUser?.profileImage" :src="userStore.currentUser.profileImage" class="w-full h-full object-cover" />
          <UserIcon v-else class="w-6 h-6 text-blue-600" />
        </div>
        <div class="flex-1 relative">
          <textarea
            v-model="commentInput"
            placeholder="따뜻한 댓글을 남겨주세요."
            class="w-full border-2 border-gray-100 rounded-xl p-4 pr-12 focus:outline-none focus:border-blue-400 transition-all resize-none min-h-[100px]"
            @keyup.ctrl.enter="handleCreateComment()"
          ></textarea>
          <button
            @click="handleCreateComment()"
            :disabled="!commentInput.trim()"
            class="absolute bottom-4 right-4 p-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 transition-colors shadow-sm"
          >
            <Send class="w-5 h-5" />
          </button>
        </div>
      </div>
    </div>

    <!-- 댓글 목록 -->
    <div class="p-6 space-y-8 min-h-[200px]">
      <div v-if="isLoading" class="flex justify-center py-10">
        <Loader2 class="w-8 h-8 animate-spin text-blue-600" />
      </div>

      <div v-else-if="comments.length === 0" class="text-center py-10 text-gray-400">
        첫 번째 댓글을 남겨보세요!
      </div>

      <div v-else class="space-y-6">
        <!-- 메인 댓글 루프 -->
        <div v-for="comment in comments" :key="comment.id" class="space-y-4">
          <div class="flex gap-4 group">
            <div class="w-10 h-10 rounded-full overflow-hidden bg-gray-100 flex-shrink-0">
              <img v-if="comment.profileImage" :src="comment.profileImage" class="w-full h-full object-cover" />
              <div v-else class="w-full h-full flex items-center justify-center text-gray-400">
                <UserIcon class="w-6 h-6" />
              </div>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center justify-between mb-1">
                <div class="flex items-center gap-2">
                  <span class="font-bold text-gray-900">{{ comment.nickname }}</span>
                  <span class="text-xs text-gray-400">{{ formatDate(comment.createdAt) }}</span>
                </div>
                <button 
                  v-if="userStore.currentUser?.id === comment.userId"
                  @click="handleDeleteComment(comment.id)"
                  class="p-1.5 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all opacity-0 group-hover:opacity-100"
                >
                  <Trash2 class="w-4 h-4" />
                </button>
              </div>
              <p class="text-gray-700 leading-relaxed whitespace-pre-wrap mb-3">{{ comment.content }}</p>
              
              <div class="flex items-center gap-4 text-sm font-medium">
                <button 
                  @click="handleToggleLike(comment.id)"
                  class="flex items-center gap-1.5 transition-colors"
                  :class="comment.isLiked ? 'text-red-500' : 'text-gray-500 hover:text-red-500'"
                >
                  <Heart class="w-4 h-4" :class="{ 'fill-current': comment.isLiked }" />
                  <span>{{ comment.likeCount }}</span>
                </button>
                <button 
                  @click="toggleReplyInput(comment.id)"
                  class="flex items-center gap-1.5 text-gray-500 hover:text-blue-600 transition-colors"
                >
                  <Reply class="w-4 h-4" />
                  <span>답글</span>
                </button>
              </div>

              <!-- 대댓글 입력창 -->
              <div v-if="activeReplyId === comment.id" class="mt-4 flex gap-3 animate-in slide-in-from-top-2 duration-200">
                <div class="flex-1 relative">
                  <input
                    :id="'reply-input-' + comment.id"
                    v-model="replyInputs[comment.id]"
                    placeholder="답글을 입력하세요..."
                    class="w-full border border-gray-200 rounded-lg py-2 px-4 pr-10 focus:outline-none focus:border-blue-400"
                    @keyup.enter="handleCreateComment(comment.id)"
                  />
                  <button 
                    @click="handleCreateComment(comment.id)"
                    class="absolute right-2 top-1/2 -translate-y-1/2 text-blue-600 hover:text-blue-800 transition-colors"
                  >
                    <Send class="w-4 h-4" />
                  </button>
                </div>
              </div>

              <!-- 대댓글 목록 -->
              <div v-if="comment.replies && comment.replies.length > 0" class="mt-4 space-y-4 border-l-2 border-gray-100 pl-4">
                <div v-for="reply in comment.replies" :key="reply.id" class="flex gap-3 group">
                  <div class="w-8 h-8 rounded-full overflow-hidden bg-gray-100 flex-shrink-0">
                    <img v-if="reply.profileImage" :src="reply.profileImage" class="w-full h-full object-cover" />
                    <UserIcon v-else class="w-5 h-5 text-gray-400 m-1.5" />
                  </div>
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center justify-between mb-1">
                      <div class="flex items-center gap-2">
                        <span class="font-bold text-gray-900 text-sm">{{ reply.nickname }}</span>
                        <span class="text-[10px] text-gray-400">{{ formatDate(reply.createdAt) }}</span>
                      </div>
                      <button 
                        v-if="userStore.currentUser?.id === reply.userId"
                        @click="handleDeleteComment(reply.id)"
                        class="p-1 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-md transition-all opacity-0 group-hover:opacity-100"
                      >
                        <Trash2 class="w-3.5 h-3.5" />
                      </button>
                    </div>
                    <p class="text-sm text-gray-700 leading-relaxed whitespace-pre-wrap mb-2">
                        <!-- 멘션 강조 -->
                        <span v-if="reply.content.startsWith('@')" class="text-blue-600 font-bold mr-1">{{ reply.content.split(' ')[0] }}</span>
                        <span>{{ reply.content.startsWith('@') ? reply.content.substring(reply.content.indexOf(' ') + 1) : reply.content }}</span>
                    </p>
                    
                    <div class="flex items-center gap-3">
                        <button 
                          @click="handleToggleLike(reply.id)"
                          class="flex items-center gap-1 text-[12px] font-medium transition-colors"
                          :class="reply.isLiked ? 'text-red-500' : 'text-gray-500 hover:text-red-500'"
                        >
                          <Heart class="w-3.5 h-3.5" :class="{ 'fill-current': reply.isLiked }" />
                          <span>{{ reply.likeCount }}</span>
                        </button>
                        <!-- 대댓글의 답글 버튼 -->
                        <button 
                          @click="toggleReplyInput(comment.id, reply.nickname)"
                          class="flex items-center gap-1 text-[12px] font-medium text-gray-500 hover:text-blue-600 transition-colors"
                        >
                          <Reply class="w-3.5 h-3.5" />
                          <span>답글</span>
                        </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
textarea {
  font-family: inherit;
}
</style>