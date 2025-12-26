<template>
  <div class="min-h-screen bg-slate-50 flex justify-center pt-16 pb-20 px-4">
    <div class="max-w-6xl w-full">
      <!-- Header -->
      <div class="text-center mb-12 no-select">
        <span class="inline-block py-1 px-3 rounded-full bg-slate-900 text-white text-[10px] font-bold tracking-[0.2em] uppercase mb-6 shadow-md">
          Step into your journey
        </span>
        <h1 class="text-5xl md:text-7xl font-black text-slate-900 mb-6 tracking-tighter">
          어떻게 여행을 <br class="md:hidden" />
          <span class="text-sky-500">시작</span>할까요?
        </h1>
        <p class="text-lg md:text-xl text-slate-500 font-medium max-w-2xl mx-auto leading-relaxed">
          나만의 세밀한 계획을 직접 세우거나, <br class="hidden md:block" />
          AI의 지능적인 분석으로 스마트한 코스를 추천받아보세요.
        </p>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-10">
        <!-- Option 1: Manual Plan -->
        <div
          @click="goToManualPlan"
          class="group relative bg-white rounded-[3rem] p-12 shadow-sm hover:shadow-2xl border border-slate-100 transition-all duration-500 cursor-pointer overflow-hidden flex flex-col items-center text-center h-[550px] transform hover:-translate-y-2"
        >
          <div class="absolute inset-0 bg-slate-900 opacity-0 group-hover:opacity-[0.02] transition-opacity duration-500"></div>
          
          <div class="relative z-10 flex flex-col items-center h-full justify-between py-10">
            <div class="w-28 h-28 bg-slate-50 rounded-[2.5rem] flex items-center justify-center mb-8 group-hover:bg-slate-900 group-hover:text-white transition-all duration-500 shadow-inner">
              <Edit3 class="w-12 h-12" />
            </div>

            <div>
              <h2 class="text-3xl font-black text-slate-900 mb-4 tracking-tight">직접 계획하기</h2>
              <p class="text-slate-500 font-medium leading-relaxed max-w-xs mx-auto">
                빈 캔버스에서 나만의 일정을<br />하나씩 자유롭게 채워넣고 싶어요.
              </p>
            </div>

            <div class="mt-10 px-10 py-4 border-2 border-slate-900 rounded-2xl text-slate-900 font-black text-sm group-hover:bg-slate-900 group-hover:text-white transition-all duration-300 shadow-lg shadow-slate-100 uppercase tracking-widest">
              빈 일정으로 시작
            </div>
          </div>
        </div>

        <!-- Option 2: AI Auto Plan -->
        <div
          @click="openAiModal"
          class="group relative bg-slate-900 rounded-[3rem] p-12 shadow-2xl transition-all duration-500 cursor-pointer overflow-hidden flex flex-col items-center text-center h-[550px] transform hover:-translate-y-2"
        >
          <!-- Background Effects -->
          <div class="absolute top-0 right-0 w-64 h-64 bg-sky-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2 group-hover:bg-sky-500/30 transition-all"></div>
          <div class="absolute bottom-0 left-0 w-64 h-64 bg-indigo-500/20 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2 group-hover:bg-indigo-500/30 transition-all"></div>

          <!-- Animated Badge -->
          <div class="absolute top-8 right-8 flex items-center gap-2 px-4 py-2 bg-white/10 backdrop-blur-md rounded-full border border-white/10">
            <span class="relative flex h-2 w-2">
              <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-sky-400 opacity-75"></span>
              <span class="relative inline-flex rounded-full h-2 w-2 bg-sky-500"></span>
            </span>
            <span class="text-[10px] font-black text-white uppercase tracking-widest">Recommended</span>
          </div>

          <div class="relative z-10 flex flex-col items-center h-full justify-between py-10">
            <div class="w-28 h-28 bg-white/10 backdrop-blur-xl rounded-[2.5rem] flex items-center justify-center mb-8 group-hover:scale-110 transition-all duration-500 border border-white/10 shadow-2xl">
              <Sparkles class="w-12 h-12 text-sky-400 animate-pulse" />
            </div>

            <div>
              <h2 class="text-3xl font-black text-white mb-4 tracking-tight">AI 코스 추천</h2>
              <p class="text-slate-400 font-medium leading-relaxed max-w-xs mx-auto">
                여행지, 기간, 스타일만 알려주세요.<br />당신의 취향을 반영한 똑똑한 여행 루트를 설계합니다.
              </p>
            </div>

            <div class="mt-10 px-10 py-4 bg-sky-500 rounded-2xl text-white font-black text-sm hover:bg-sky-400 transition-all duration-300 shadow-xl shadow-sky-900/20 uppercase tracking-widest flex items-center gap-2">
              AI로 완성 <ArrowRight class="w-4 h-4" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- AI Planning Modal -->
    <AiPlanningModal
      v-if="showAiModal"
      @close="closeAiModal"
      @apply="handleAiApply"
    />

    <!-- Scroll to Top Button -->
    <transition
      enter-active-class="transition duration-300 ease-out"
      enter-from-class="translate-y-10 opacity-0"
      enter-to-class="translate-y-0 opacity-100"
      leave-active-class="transition duration-200 ease-in"
      leave-from-class="translate-y-0 opacity-100"
      leave-to-class="translate-y-10 opacity-0"
    >
      <button
        v-if="showScrollTop"
        @click="scrollToTop"
        class="fixed bottom-20 right-8 z-50 w-14 h-14 bg-white border border-slate-100 rounded-full shadow-2xl flex items-center justify-center text-slate-900 hover:bg-slate-900 hover:text-white hover:-translate-y-1 transition-all duration-300 group"
        title="맨 위로"
      >
        <ArrowUp class="w-6 h-6 group-hover:animate-bounce" />
      </button>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { Sparkles, Edit3, ArrowRight, ArrowUp } from "lucide-vue-next";
import AiPlanningModal from "@/components/planner/AiPlanningModal.vue";
import { usePlannerStore } from "@/stores/planner";

const router = useRouter();
const plannerStore = usePlannerStore();
const showAiModal = ref(false);

const goToManualPlan = () => {
  router.push({ name: "planner-editor", params: { id: "new" } });
};

const openAiModal = () => {
  showAiModal.value = true;
};

const closeAiModal = () => {
  showAiModal.value = false;
};

const handleAiApply = (aiPlanData: any) => {
  plannerStore.setPendingAiPlan(aiPlanData);
  showAiModal.value = false;
  router.push({
    name: "planner-editor",
    params: { id: "new" },
  });
};

// Scroll to Top Logic
const showScrollTop = ref(false);
const checkScroll = () => {
  showScrollTop.value = window.scrollY > 100;
};

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

onMounted(() => {
  showAiModal.value = false;
  window.addEventListener("scroll", checkScroll);
});

onUnmounted(() => {
  window.removeEventListener("scroll", checkScroll);
});
</script>

<style scoped>
.no-select {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}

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
