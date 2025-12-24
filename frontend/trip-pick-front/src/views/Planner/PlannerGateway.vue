<template>
  <div
    class="min-h-[calc(100vh-80px)] flex flex-col items-center justify-center bg-gray-50 p-4"
  >
    <div class="text-center mb-12 animate-fade-in-up">
      <h1 class="text-4xl font-bold text-gray-900 mb-4">
        새로운 여행을 계획해보세요
      </h1>
      <p class="text-gray-600 text-lg">
        어떤 방식으로 여행을 시작하시겠습니까?
      </p>
    </div>

    <div class="flex flex-col md:flex-row gap-8 max-w-5xl w-full px-4">
      <!-- Option 1: Manual Plan -->
      <div
        @click="goToManualPlan"
        class="group flex-1 bg-white rounded-3xl p-8 md:p-12 shadow-sm hover:shadow-xl border-2 border-transparent hover:border-gray-200 transition-all duration-300 cursor-pointer relative overflow-hidden flex flex-col items-center text-center h-[500px]"
      >
        <div
          class="absolute inset-0 bg-gradient-to-br from-gray-50 to-gray-100 opacity-0 group-hover:opacity-100 transition-opacity duration-300"
        ></div>

        <div
          class="relative z-10 flex flex-col items-center h-full justify-center"
        >
          <div
            class="w-24 h-24 bg-gray-100 rounded-full flex items-center justify-center mb-8 group-hover:scale-110 transition-transform duration-300"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="h-10 w-10 text-gray-600"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
              />
            </svg>
          </div>

          <h2 class="text-2xl font-bold text-gray-900 mb-4">직접 계획하기</h2>
          <p class="text-gray-600 mb-8 max-w-xs">
            빈 캔버스에서 나만의 일정을 하나씩 자유롭게 채워넣고 싶어요.
          </p>

          <span
            class="inline-block px-6 py-3 border border-gray-300 rounded-full text-gray-700 font-medium group-hover:bg-gray-900 group-hover:text-white group-hover:border-transparent transition-colors duration-300"
          >
            빈 일정으로 시작
          </span>
        </div>
      </div>

      <!-- Option 2: AI Auto Plan -->
      <div
        @click="openAiModal"
        class="group flex-1 bg-white rounded-3xl p-8 md:p-12 shadow-sm hover:shadow-2xl border-2 border-transparent hover:border-blue-100 transition-all duration-300 cursor-pointer relative overflow-hidden flex flex-col items-center text-center h-[500px]"
      >
        <div
          class="absolute inset-0 bg-gradient-to-br from-blue-50 to-indigo-50 opacity-0 group-hover:opacity-100 transition-opacity duration-300"
        ></div>

        <!-- Animated Badge -->
        <div class="absolute top-6 right-6">
          <span class="relative flex h-3 w-3">
            <span
              class="animate-ping absolute inline-flex h-full w-full rounded-full bg-blue-400 opacity-75"
            ></span>
            <span
              class="relative inline-flex rounded-full h-3 w-3 bg-blue-500"
            ></span>
          </span>
        </div>

        <div
          class="relative z-10 flex flex-col items-center h-full justify-center"
        >
          <div
            class="w-24 h-24 bg-blue-50 rounded-full flex items-center justify-center mb-8 group-hover:scale-110 transition-transform duration-300 shadow-inner"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="h-10 w-10 text-blue-600"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M13 10V3L4 14h7v7l9-11h-7z"
              />
            </svg>
          </div>

          <h2 class="text-2xl font-bold text-gray-900 mb-2">AI 자동 생성</h2>

          <p class="text-gray-600 mb-8 max-w-xs">
            여행지, 기간, 스타일만 알려주세요.<br />AI가 1분 만에 맞춤형 코스를
            뚝딱!
          </p>

          <span
            class="inline-block px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-full font-medium shadow-lg hover:shadow-xl hover:-translate-y-1 transition-all duration-300 flex items-center gap-2"
          >
            <Sparkles class="w-5 h-5" />
            AI로 1분 만에 완성
          </span>
        </div>
      </div>
    </div>

    <!-- AI Planning Modal (Placeholder for now) -->
    <AiPlanningModal
      v-if="showAiModal"
      @close="closeAiModal"
      @apply="handleAiApply"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { Sparkles } from "lucide-vue-next";
// AiPlanningModal 추후 실제 구현 후 import 경로 확인 필요
import AiPlanningModal from "@/components/planner/AiPlanningModal.vue";
import { usePlannerStore } from "@/stores/planner";

const router = useRouter();
const plannerStore = usePlannerStore();
const showAiModal = ref(false);

const goToManualPlan = () => {
  // 새 플래너 생성 페이지(또는 빈 에디터)로 이동
  // ID 없이 이동하면 새 글 작성 모드로 간주하는 PlannerEditor 로직 활용
  router.push({ name: "planner-editor", params: { id: "new" } });
};

const openAiModal = () => {
  showAiModal.value = true;
};

const closeAiModal = () => {
  showAiModal.value = false;
};

const handleAiApply = (aiPlanData: any) => {
  // Pinia Store에 데이터 저장 후 이동
  plannerStore.setPendingAiPlan(aiPlanData);

  router.push({
    name: "planner-editor",
    params: { id: "new" },
  });
};
</script>

<style scoped>
.animate-fade-in-up {
  animation: fadeInUp 0.8s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
