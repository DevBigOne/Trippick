<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { Search, MapPin, Calendar, ArrowRight, ChevronDown } from "lucide-vue-next";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();
const keyword = ref("");
const backgroundImage = ref("");

const emit = defineEmits(["navigate"]);

// 이미지 컬렉션 (유명 도시 및 계절 테마)
const backgrounds = {
  spring: {
    day: [
      "https://images.unsplash.com/photo-1528114039593-4366cc08227d?q=80&w=2000&auto=format&fit=crop", // 한국 고궁 봄
      "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?q=80&w=2000&auto=format&fit=crop", // 벚꽃 길
      "https://images.unsplash.com/photo-1522748906645-95d8adfd66c7?q=80&w=2000&auto=format&fit=crop", // 들꽃
    ],
    night: [
      "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?q=80&w=2000&auto=format&fit=crop", // 서울 야경
      "https://images.unsplash.com/photo-1506744038136-46273834b3fb?q=80&w=2000&auto=format&fit=crop", // 밤의 고궁
    ],
  },
  summer: {
    day: [
      "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=2000&auto=format&fit=crop", // 시원한 해변
      "https://images.unsplash.com/photo-1519046904884-53103b34b206?q=80&w=2000&auto=format&fit=crop", // 에메랄드 바다
      "https://images.unsplash.com/photo-1506929194767-3932735c1f1f?q=80&w=2000&auto=format&fit=crop", // 여름 숲
    ],
    night: [
      "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?q=80&w=2000&auto=format&fit=crop", // 별 쏟아지는 밤
      "https://images.unsplash.com/photo-1516483638261-f4dbaf036963?q=80&w=2000&auto=format&fit=crop", // 밤의 해안가
    ],
  },
  autumn: {
    day: [
      "https://images.unsplash.com/photo-1507371341162-fe63240e8a50?q=80&w=2000&auto=format&fit=crop", // 단풍 가득한 길
      "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?q=80&w=2000&auto=format&fit=crop", // 가을 산책로
      "https://images.unsplash.com/photo-1505761671935-60b3a7427bad?q=80&w=2000&auto=format&fit=crop", // 노을 지는 들판
    ],
    night: [
      "https://images.unsplash.com/photo-1509565840034-3c385bbe6451?q=80&w=2000&auto=format&fit=crop", // 가을 밤의 도시
      "https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?q=80&w=2000&auto=format&fit=crop", // 가을 밤 정취
    ],
  },
  winter: {
    day: [
      "https://images.unsplash.com/photo-1491002052546-bf38f186af56?q=80&w=2000&auto=format&fit=crop", // 설경
      "https://images.unsplash.com/photo-1548263594-a71c35850637?q=80&w=2000&auto=format&fit=crop", // 눈 덮인 산
      "https://images.unsplash.com/photo-1516466723877-e4ec1d736c8a?q=80&w=2000&auto=format&fit=crop", // 겨울 숲
    ],
    night: [
      "https://images.unsplash.com/photo-1483664852095-d6cc6870702d?q=80&w=2000&auto=format&fit=crop", // 밤의 눈 내리는 마을
      "https://images.unsplash.com/photo-1511447333015-45b65e60f6d5?q=80&w=2000&auto=format&fit=crop", // 오로라 밤하늘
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
  if (userStore.isLoggedIn) {
    router.push("/planner/create");
  } else {
    emit("navigate", "login");
  }
};
</script>

<template>
  <div class="relative w-full h-[80vh] min-h-[600px] flex items-center justify-center overflow-hidden bg-slate-950">
    <!-- 배경 이미지 및 오버레이 -->
    <div class="absolute inset-0 z-0">
      <!-- 기본 배경 그라데이션 (이미지 로딩 전 노출되어 검은 화면 방지) -->
      <div class="absolute inset-0 bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900"></div>
      
      <!-- 동적 배경 이미지 -->
      <transition name="fade" appear>
        <img
          v-if="backgroundImage"
          :key="backgroundImage"
          :src="backgroundImage"
          alt="Seasonal Travel Background"
          class="w-full h-full object-cover absolute inset-0 transition-opacity duration-1000"
          @error="(e) => (e.target as HTMLImageElement).style.display = 'none'"
        />
      </transition>
      <!-- 오버레이: 이미지를 살리면서 텍스트 가독성 확보 -->
      <div class="absolute inset-0 bg-black/40"></div>
    </div>

    <!-- 메인 콘텐츠 -->
    <div class="relative z-10 container mx-auto px-4 text-center text-white">
      <div class="mb-8 fade-in-up">
        <span class="inline-block py-1 px-3 rounded-full bg-white/10 backdrop-blur-sm border border-white/20 text-xs md:text-sm font-bold tracking-widest uppercase mb-6 text-blue-200">
          Smart Travel Planner
        </span>
        <h1 class="text-5xl md:text-8xl font-black tracking-tighter mb-6 leading-tight drop-shadow-2xl">
          당신의 여행을 <br class="md:hidden" />
          <span class="text-sky-400">AI</span>로
          <span class="text-sky-400 relative inline-block ml-2">
            Pick
            <svg class="absolute w-full h-3 -bottom-1 left-0 text-sky-400/50" viewBox="0 0 100 10" preserveAspectRatio="none">
              <path d="M0 5 Q 50 10 100 5" stroke="currentColor" stroke-width="8" fill="none" />
            </svg>
          </span>하세요
        </h1>
      </div>

      <p class="text-lg md:text-2xl mb-12 text-gray-200 font-medium tracking-tight drop-shadow-md fade-in-up delay-100 max-w-4xl mx-auto leading-relaxed no-select">
        국내 수천 개의 여행 코스를 탐색하고, 당신만의 특별한 이야기를 시작해보세요.
      </p>

      <!-- 주요 액션 버튼 -->
      <div class="flex flex-col sm:flex-row items-center justify-center gap-4 fade-in-up delay-200">
        <button
          @click="goToPlanner"
          class="group px-10 py-4 bg-slate-900/80 backdrop-blur-md hover:bg-slate-900 text-white rounded-full text-lg font-bold transition-all duration-300 shadow-2xl flex items-center gap-2 border border-white/10"
        >
          <Calendar class="w-5 h-5 text-blue-300" />
          여행 계획 시작하기
          <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
        </button>

        <button
          @click="handleSearch"
          class="px-10 py-4 bg-white/10 backdrop-blur-md hover:bg-white/20 text-white rounded-full text-lg font-bold transition-all duration-300 shadow-xl flex items-center gap-2 border border-white/20"
        >
          <Search class="w-5 h-5 text-white/70" />
          여행지 검색
        </button>
      </div>
    </div>

    <!-- 스크롤 유도 -->
    <div class="absolute bottom-10 left-0 right-0 flex flex-col items-center animate-bounce text-white drop-shadow-2xl no-select">
      <span class="text-xs font-black uppercase tracking-[0.2em] mb-2">아래로 스크롤</span>
      <ChevronDown class="w-5 h-5 text-sky-400" />
    </div>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 1s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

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
