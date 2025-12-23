<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { Search, MapPin, Calendar, ArrowRight } from "lucide-vue-next";

const router = useRouter();
const keyword = ref("");

const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ name: "search", query: { q: keyword.value } });
  }
};

const goToPlanner = () => {
  router.push("/plan/write");
};
</script>

<template>
  <div class="relative w-full h-[80vh] min-h-[600px] flex items-center justify-center overflow-hidden">
    <!-- 배경 이미지 및 오버레이 -->
    <div class="absolute inset-0 z-0">
      <!-- Unsplash 이미지: 아름다운 여행 풍경 (제주도 또는 바다 느낌) -->
      <img
        src="https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?q=80&w=2940&auto=format&fit=crop"
        alt="Travel Background"
        class="w-full h-full object-cover"
      />
      <div class="absolute inset-0 bg-gradient-to-b from-black/30 via-black/20 to-black/60"></div>
    </div>

    <!-- 메인 콘텐츠 -->
    <div class="relative z-10 container mx-auto px-4 text-center text-white">
      <h1 class="text-5xl md:text-7xl font-bold mb-6 tracking-tight drop-shadow-lg fade-in-up">
        당신의 여행을 <br class="md:hidden" />
        <span class="text-blue-400">Pick</span>하세요
      </h1>

      <p class="text-xl md:text-2xl mb-10 text-gray-100 font-light drop-shadow-md fade-in-up delay-100">
        나만의 여행 코스를 계획하고, 다른 여행자들과 공유해보세요.
      </p>

      <!-- 주요 액션 버튼 -->
      <div class="flex flex-col sm:flex-row items-center justify-center gap-4 fade-in-up delay-200">
        <button
          @click="goToPlanner"
          class="group px-8 py-4 bg-blue-600 hover:bg-blue-500 text-white rounded-full text-lg font-semibold transition-all duration-300 shadow-lg hover:shadow-blue-500/30 flex items-center gap-2"
        >
          <Calendar class="w-5 h-5" />
          여행 계획 시작하기
          <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
        </button>

        <!-- 선택 사항: 간단한 검색 버튼 또는 투명한 보조 버튼 -->
        <button
          class="px-8 py-4 bg-white/10 hover:bg-white/20 backdrop-blur-sm border border-white/30 text-white rounded-full text-lg font-medium transition-all duration-300 flex items-center gap-2"
        >
          <Search class="w-5 h-5" />
          여행지 검색
        </button>
      </div>
    </div>

    <!-- 스크롤 유도 -->
    <div class="absolute bottom-8 left-1/2 transform -translate-x-1/2 animate-bounce text-white/70">
      <span class="text-sm">Scroll to explore</span>
    </div>
  </div>
</template>

<style scoped>
.fade-in-up {
  animation: fadeInUp 0.8s ease-out forwards;
  opacity: 0;
  transform: translateY(20px);
}

.delay-100 {
  animation-delay: 0.2s;
}

.delay-200 {
  animation-delay: 0.4s;
}

@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
