<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { Search, MapPin, Calendar, ArrowRight } from "lucide-vue-next";

const router = useRouter();
const keyword = ref("");
const backgroundImage = ref("");

// 이미지 컬렉션 (유명 도시 및 계절 테마)
const backgrounds = {
  spring: {
    day: [
      "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?q=80&w=2000&auto=format&fit=crop", // 교토 벚꽃 거리
      "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?q=80&w=2000&auto=format&fit=crop", // 파리 에펠탑 봄
      "https://images.unsplash.com/photo-1522748906645-95d8adfd66c7?q=80&w=2000&auto=format&fit=crop", // 꽃밭 풍경
    ],
    night: [
      "https://images.unsplash.com/photo-1524230659092-07f99a75c013?q=80&w=2000&auto=format&fit=crop", // 도쿄 야경
      "https://images.unsplash.com/photo-1500313830540-7b6650a74fd0?q=80&w=2000&auto=format&fit=crop", // 뉴욕 야경
    ],
  },
  summer: {
    day: [
      "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=2000&auto=format&fit=crop", // 니스 해변
      "https://images.unsplash.com/photo-1533105079780-92b9be482077?q=80&w=2000&auto=format&fit=crop", // 산토리니
      "https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?q=80&w=2000&auto=format&fit=crop", // 베니스 운하
    ],
    night: [
      "https://images.unsplash.com/photo-1516483638261-f4dbaf036963?q=80&w=2000&auto=format&fit=crop", // 친퀘테레 야경
      "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?q=80&w=2000&auto=format&fit=crop", // 별이 쏟아지는 밤
    ],
  },
  autumn: {
    day: [
      "https://images.unsplash.com/photo-1507371341162-fe63240e8a50?q=80&w=2000&auto=format&fit=crop", // 캐나다 단풍
      "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?q=80&w=2000&auto=format&fit=crop", // 시카고 가을
      "https://images.unsplash.com/photo-1505761671935-60b3a7427bad?q=80&w=2000&auto=format&fit=crop", // 런던 가을
    ],
    night: [
      "https://images.unsplash.com/photo-1509565840034-3c385bbe6451?q=80&w=2000&auto=format&fit=crop", // 프라하 야경
      "https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?q=80&w=2000&auto=format&fit=crop", // 런던 타워브릿지 야경
    ],
  },
  winter: {
    day: [
      "https://images.unsplash.com/photo-1491002052546-bf38f186af56?q=80&w=2000&auto=format&fit=crop", // 알프스 설경
      "https://images.unsplash.com/photo-1548263594-a71c35850637?q=80&w=2000&auto=format&fit=crop", // 아이슬란드
      "https://images.unsplash.com/photo-1516466723877-e4ec1d736c8a?q=80&w=2000&auto=format&fit=crop", // 홋카이도
      "https://images.unsplash.com/photo-1513407030348-c983a97b98d8?q=80&w=2000&auto=format&fit=crop", // 교토 눈 내리는 날
      "https://images.unsplash.com/photo-1517299321609-52687d1bc55a?q=80&w=2000&auto=format&fit=crop", // 뉴욕 눈 내리는 거리
    ],
    night: [
      "https://images.unsplash.com/photo-1483664852095-d6cc6870702d?q=80&w=2000&auto=format&fit=crop", // 겨울 산장
      "https://images.unsplash.com/photo-1519681393784-d120267933ba?q=80&w=2000&auto=format&fit=crop", // 눈 내리는 밤 거리
      "https://images.unsplash.com/photo-1514539079130-25950c84af65?q=80&w=2000&auto=format&fit=crop", // 프라하 성 야경
      "https://images.unsplash.com/photo-1542640244-7e672d6cef21?q=80&w=2000&auto=format&fit=crop", // 삿포로 운하 야경
      "https://images.unsplash.com/photo-1511447333015-45b65e60f6d5?q=80&w=2000&auto=format&fit=crop", // 겨울 오로라
      "https://images.unsplash.com/photo-1518241353330-0f7941c2d9b5?q=80&w=2000&auto=format&fit=crop", // 록펠러 센터 크리스마스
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
          class="w-full h-full object-cover absolute inset-0"
        />
      </transition>
      <!-- 오버레이: 이미지를 살리면서 텍스트 가독성 확보 -->
      <div class="absolute inset-0 bg-black/40"></div>
    </div>

    <!-- 메인 콘텐츠 -->
    <div class="relative z-10 container mx-auto px-4 text-center text-white">
      <div class="mb-8 fade-in-up">
        <span class="inline-block py-1 px-3 rounded-full bg-white/10 backdrop-blur-sm border border-white/20 text-xs md:text-sm font-bold tracking-widest uppercase mb-6 text-blue-200">
          Premium Travel Planner
        </span>
        <h1 class="text-5xl md:text-8xl font-black tracking-tighter mb-6 leading-tight drop-shadow-2xl">
          당신의 여행을 <br class="md:hidden" />
          <span class="text-sky-400 relative inline-block">
            Pick
            <svg class="absolute w-full h-3 -bottom-1 left-0 text-sky-400/50" viewBox="0 0 100 10" preserveAspectRatio="none">
              <path d="M0 5 Q 50 10 100 5" stroke="currentColor" stroke-width="8" fill="none" />
            </svg>
          </span>하세요
        </h1>
      </div>

      <p class="text-lg md:text-2xl mb-12 text-gray-200 font-medium tracking-tight drop-shadow-md fade-in-up delay-100 max-w-2xl mx-auto leading-relaxed">
        전 세계 수천 개의 여행 코스를 탐색하고,<br class="hidden md:block" />
        당신만의 특별한 이야기를 시작해보세요.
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
    <div class="absolute bottom-8 left-1/2 transform -translate-x-1/2 animate-bounce text-white/70">
      <span class="text-sm">Scroll to explore</span>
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
