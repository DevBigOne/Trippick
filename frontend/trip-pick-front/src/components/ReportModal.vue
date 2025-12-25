<script setup lang="ts">
import { ref } from "vue";
import { AlertTriangle, Send, X } from "lucide-vue-next";
import Modal from "./Modal.vue";
import { useNotificationStore } from "@/stores/notification";
import axios from "axios";

const props = defineProps<{
  isOpen: boolean;
  targetType: "PLAN" | "COMMENT";
  targetId: string | number;
}>();

const emit = defineEmits(["close", "reported"]);
const notificationStore = useNotificationStore();

const reasonCategory = ref("");
const reasonDetails = ref("");
const isLoading = ref(false);

const categories = [
  "부적절한 홍보/스팸",
  "욕설 및 비하 발언",
  "개인정보 노출",
  "음란성/불건전한 내용",
  "기타 사유"
];

const handleSubmit = async () => {
  if (!reasonCategory.value) {
    notificationStore.show("알림", "신고 사유를 선택해주세요.", "info");
    return;
  }

  isLoading.value = true;
  try {
    await axios.post("/api/reports", {
      targetType: props.targetType,
      targetId: props.targetId,
      reasonCategory: reasonCategory.value,
      reasonDetails: reasonDetails.value
    });
    
    notificationStore.show("접수 완료", "신고가 정상적으로 접수되었습니다. 깨끗한 커뮤니티를 위해 힘써주셔서 감사합니다.", "success");
    emit("reported");
    handleClose();
  } catch (error: any) {
    notificationStore.show("오류", error.response?.data?.message || "신고 접수 중 오류가 발생했습니다.", "error");
  } finally {
    isLoading.value = false;
  }
};

const handleClose = () => {
  reasonCategory.value = "";
  reasonDetails.value = "";
  emit("close");
};
</script>

<template>
  <Modal :isOpen="isOpen" @close="handleClose" maxWidth="max-w-md">
    <div class="p-8">
      <div class="flex items-center gap-4 mb-8">
        <div class="p-3 bg-red-100 text-red-600 rounded-2xl">
          <AlertTriangle class="w-6 h-6" />
        </div>
        <div>
          <h2 class="text-2xl font-black text-slate-900 tracking-tighter">콘텐츠 신고</h2>
          <p class="text-sm font-bold text-slate-400">부적절한 내용을 신고해 주세요</p>
        </div>
      </div>

      <div class="space-y-6">
        <!-- 카테고리 선택 -->
        <div class="space-y-2">
          <label class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Reason Category</label>
          <div class="grid grid-cols-1 gap-2">
            <button 
              v-for="cat in categories" 
              :key="cat"
              @click="reasonCategory = cat"
              class="w-full px-4 py-3 text-left text-sm font-bold rounded-xl border transition-all"
              :class="reasonCategory === cat ? 'bg-red-50 border-red-200 text-red-600 shadow-sm' : 'bg-slate-50 border-slate-100 text-slate-600 hover:bg-white'"
            >
              {{ cat }}
            </button>
          </div>
        </div>

        <!-- 상세 설명 -->
        <div class="space-y-2">
          <label class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Details (Optional)</label>
          <textarea 
            v-model="reasonDetails"
            rows="4"
            placeholder="상세한 사유를 작성해주시면 운영에 큰 도움이 됩니다."
            class="w-full p-4 bg-slate-50 border border-slate-100 rounded-2xl focus:ring-4 focus:ring-red-500/10 focus:bg-white outline-none text-sm font-bold text-slate-900 shadow-inner resize-none transition-all"
          ></textarea>
        </div>

        <div class="flex gap-3 pt-4">
          <button @click="handleClose" class="flex-1 py-4 text-slate-400 font-black text-sm hover:bg-slate-50 rounded-2xl transition-all">취소</button>
          <button 
            @click="handleSubmit" 
            :disabled="isLoading || !reasonCategory"
            class="flex-1 py-4 bg-slate-900 text-white font-black text-sm rounded-2xl shadow-xl hover:bg-slate-800 transition-all active:scale-95 disabled:opacity-50"
          >
            {{ isLoading ? '처리 중...' : '신고하기' }}
          </button>
        </div>
      </div>
    </div>
  </Modal>
</template>
