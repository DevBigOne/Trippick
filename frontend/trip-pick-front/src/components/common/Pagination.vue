<script setup lang="ts">
import { computed } from "vue";
import { ChevronLeft, ChevronRight } from "lucide-vue-next";

// 페이지네이션 컴포넌트 Props 정의
const props = defineProps<{
  currentPage: number; // 현재 페이지 번호 (0부터 시작)
  totalPages: number; // 전체 페이지 수
  maxVisibleButtons?: number; // 한 번에 표시할 최대 페이지 버튼 수 (기본값: 5)
}>();

// 이벤트 정의: 페이지 변경 시 부모에게 알림
const emit = defineEmits(["page-change"]);

// 보여줄 페이지 번호 계산 로직
const visiblePages = computed(() => {
  const max = props.maxVisibleButtons || 5;
  const current = props.currentPage + 1; // 화면 표시용 (1부터 시작)
  const total = props.totalPages;

  // 전체 페이지가 최대 표시 개수보다 적으면 전체 표시
  if (total <= max) {
    return Array.from({ length: total }, (_, i) => i + 1);
  }

  // 현재 페이지를 중심으로 앞뒤 페이지 계산
  let start = current - Math.floor(max / 2);
  let end = current + Math.floor(max / 2);

  // 시작 페이지 보정
  if (start < 1) {
    start = 1;
    end = Math.min(max, total);
  }

  // 끝 페이지 보정
  if (end > total) {
    end = total;
    start = Math.max(1, end - max + 1);
  }

  return Array.from({ length: end - start + 1 }, (_, i) => start + i);
});

// 페이지 변경 핸들러
const changePage = (page: number) => {
  // 유효한 범위인지 확인하고 현재 페이지가 아닐 경우에만 이벤트 발생
  if (page >= 0 && page < props.totalPages && page !== props.currentPage) {
    emit("page-change", page);
  }
};
</script>

<template>
  <div
    v-if="totalPages > 0"
    class="flex justify-center items-center gap-2 mt-8"
  >
    <button
      @click="changePage(currentPage - 1)"
      :disabled="currentPage === 0"
      class="p-2 rounded-lg border border-gray-200 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
      aria-label="Previous Page"
    >
      <ChevronLeft class="w-5 h-5 text-gray-600" />
    </button>

    <div class="flex gap-1">
      <button
        v-for="page in visiblePages"
        :key="page"
        @click="changePage(page - 1)"
        class="w-10 h-10 rounded-lg text-sm font-medium transition-colors border"
        :class="
          currentPage === page - 1
            ? 'bg-purple-600 text-white border-purple-600'
            : 'bg-white text-gray-700 border-gray-200 hover:bg-purple-50 hover:text-purple-600 hover:border-purple-200'
        "
      >
        {{ page }}
      </button>
    </div>

    <button
      @click="changePage(currentPage + 1)"
      :disabled="currentPage >= totalPages - 1"
      class="p-2 rounded-lg border border-gray-200 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
      aria-label="Next Page"
    >
      <ChevronRight class="w-5 h-5 text-gray-600" />
    </button>
  </div>
</template>
