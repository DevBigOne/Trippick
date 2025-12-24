<script setup lang="ts">
import { computed } from "vue";
import { ChevronLeft, ChevronRight, ChevronsLeft, ChevronsRight } from "lucide-vue-next";

// 페이지네이션 컴포넌트 Props 정의
const props = defineProps<{
  currentPage: number; // 현재 페이지 번호 (0부터 시작)
  totalPages: number; // 전체 페이지 수
  maxVisibleButtons?: number; // 한 번에 표시할 최대 페이지 버튼 수 (기본값: 5)
}>();

// 이벤트 정의: 페이지 변경 시 부모에게 알림
const emit = defineEmits(["page-change"]);

// 보여줄 페이지 번호 계산 로직 (고정 블록 방식)
const visiblePages = computed(() => {
  const max = props.maxVisibleButtons || 5;
  const total = props.totalPages;
  
  // 현재 페이지가 속한 블록 계산 (예: 0~4페이지는 0번 블록)
  const currentBlock = Math.floor(props.currentPage / max);
  
  const start = currentBlock * max + 1;
  const end = Math.min(start + max - 1, total);

  const pages = [];
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }
  return pages;
});

// 페이지 변경 핸들러
const changePage = (page: number) => {
  if (page >= 0 && page < props.totalPages && page !== props.currentPage) {
    emit("page-change", page);
  }
};
</script>

<template>
  <div
    v-if="totalPages > 0"
    class="flex justify-center items-center gap-2 mt-16"
  >
    <!-- 처음 페이지 -->
    <button
      @click="changePage(0)"
      :disabled="currentPage === 0"
      class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed"
      title="처음 페이지"
    >
      <ChevronsLeft class="w-5 h-5" />
    </button>

    <!-- 이전 페이지 -->
    <button
      @click="changePage(currentPage - 1)"
      :disabled="currentPage === 0"
      class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed"
      title="이전 페이지"
    >
      <ChevronLeft class="w-5 h-5" />
    </button>

    <div class="flex gap-2 mx-2">
      <button
        v-for="page in visiblePages"
        :key="page"
        @click="changePage(page - 1)"
        class="w-11 h-11 rounded-xl text-sm font-black transition-all border shadow-sm"
        :class="
          currentPage === page - 1
            ? 'bg-slate-900 text-white border-slate-900 shadow-slate-200'
            : 'bg-white text-slate-500 border-slate-100 hover:bg-slate-50'
        "
      >
        {{ page }}
      </button>
    </div>

    <!-- 다음 페이지 -->
    <button
      @click="changePage(currentPage + 1)"
      :disabled="currentPage >= totalPages - 1"
      class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed"
      title="다음 페이지"
    >
      <ChevronRight class="w-5 h-5" />
    </button>

    <!-- 마지막 페이지 -->
    <button
      @click="changePage(totalPages - 1)"
      :disabled="currentPage >= totalPages - 1"
      class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed"
      title="마지막 페이지"
    >
      <ChevronsRight class="w-5 h-5" />
    </button>
  </div>
</template>
