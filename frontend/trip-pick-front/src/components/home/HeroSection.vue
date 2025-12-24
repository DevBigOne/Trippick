<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { Search, MapPin, Calendar, ArrowRight } from "lucide-vue-next";

const router = useRouter();
const keyword = ref("");
const backgroundImage = ref("");

// 이미지 컬렉션 (Unsplash 고화질 이미지)
const backgrounds = {
  spring: {
    day: [
      "https://images.unsplash.com/photo-1490750967868-58cb75069ed6?q=80&w=2000&auto=format&fit=crop", // 벚꽃
      "https://images.unsplash.com/photo-1522748906645-95d8adfd66c7?q=80&w=2000&auto=format&fit=crop", // 꽃밭
    ],
    night: [
      "https://images.unsplash.com/photo-1524230659092-07f99a75c013?q=80&w=2000&auto=format&fit=crop", // 밤 도시
    ],
  },
  summer: {
    day: [
      "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=2000&auto=format&fit=crop", // 해변
      "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=2000&auto=format&fit=crop", // 스위스 풍경
    ],
    night: [
      "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?q=80&w=2000&auto=format&fit=crop", // 별이 쏟아지는 밤
    ],
  },
  autumn: {
    day: [
      "https://images.unsplash.com/photo-1507371341162-fe63240e8a50?q=80&w=2000&auto=format&fit=crop", // 단풍
    ],
    night: [
      "https://images.unsplash.com/photo-1509565840034-3c385bbe6451?q=80&w=2000&auto=format&fit=crop", // 가을 밤
    ],
  },
  winter: {
    day: [
      "https://images.unsplash.com/photo-1491002052546-bf38f186af56?q=80&w=2000&auto=format&fit=crop", // 설경
    ],
    night: [
      "https://images.unsplash.com/photo-1483664852095-d6cc6870702d?q=80&w=2000&auto=format&fit=crop", // 겨울 산장 밤
    ],
  },
};

const setSeasonalBackground = () => {
  const now = new Date();
  const month = now.getMonth() + 1; // 1-12
  const hour = now.getHours(); // 0-23

  // 계절 판별
  let season: "spring" | "summer" | "autumn" | "winter" = "spring";
  if (month >= 3 && month <= 5) season = "spring";
  else if (month >= 6 && month <= 8) season = "summer";
  else if (month >= 9 && month <= 11) season = "autumn";
  else season = "winter";

  // 시간 판별 (오전 6시 ~ 오후 6시: 낮)
  const timeOfDay = hour >= 6 && hour < 18 ? "day" : "night";

  // 해당 컬렉션에서 랜덤 선택
  const collection = backgrounds[season][timeOfDay];
  const randomIndex = Math.floor(Math.random() * collection.length);
  backgroundImage.value = collection[randomIndex];
};

onMounted(() => {
  setSeasonalBackground();
});

const handleSearch = () => {
  router.push("/community");
};

const goToPlanner = () => {
  router.push("/planner/new");
};
</script>

<template>
  <div class="relative w-full h-[80vh] min-h-[600px] flex items-center justify-center overflow-hidden">
    <!-- 배경 이미지 및 오버레이 -->
    <div class="absolute inset-0 z-0">
      <!-- 동적 배경 이미지 -->
      <transition name="fade" appear>
        <img
          v-if="backgroundImage"
          :src="backgroundImage"
          alt="Seasonal Travel Background"
          class="w-full h-full object-cover transition-opacity duration-1000"
        />
      </transition>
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
          @click="handleSearch"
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
