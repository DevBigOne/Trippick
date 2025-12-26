<script setup lang="ts">
import { useHotPlacesStats } from "../../composables/useHotPlaces";
import { TrendingUp, MapPin, FileText, Users } from "lucide-vue-next";

// 실제 데이터를 가져오기 위해 기존 컴포저블 사용
const { stats, isLoading, error } = useHotPlacesStats();
</script>

<template>
  <div class="w-full bg-white border-b border-gray-100 relative z-20">
    <div class="container mx-auto px-4 py-8 md:py-10">
      <!-- 로딩 상태 -->
      <div v-if="isLoading && !stats" class="flex justify-center py-4">
        <div class="animate-pulse flex gap-12 w-full justify-center">
          <div class="h-16 w-40 bg-gray-100 rounded"></div>
          <div class="h-16 w-40 bg-gray-100 rounded"></div>
          <div class="h-16 w-40 bg-gray-100 rounded"></div>
        </div>
      </div>

      <!-- 에러 상태 -->
      <div v-else-if="error" class="text-center text-gray-400 text-sm py-2">
        통계 정보를 불러오지 못했습니다.
      </div>

      <!-- 데이터 표시 (프리미엄 스타일) -->
      <div v-else class="grid grid-cols-1 md:grid-cols-3 gap-8 md:gap-0 divide-y md:divide-y-0 md:divide-x divide-gray-100">

        <!-- 누적 여행 계획 -->
        <div class="flex flex-col items-center justify-center p-6 text-center group cursor-default transition-all duration-300 hover:-translate-y-1">
          <span class="text-xs font-bold text-gray-400 uppercase tracking-[0.2em] mb-3 transition-colors group-hover:text-blue-400">Total Trip Plans</span>
          <p class="text-5xl md:text-6xl font-black text-slate-900 tracking-tighter transition-colors group-hover:text-blue-600">
            {{ stats?.totalPlans.toLocaleString() }}
          </p>
          <span class="text-sm text-gray-500 mt-2 font-medium">누적 여행 계획</span>
        </div>

        <!-- 등록된 여행지 -->
        <div class="flex flex-col items-center justify-center p-6 text-center group cursor-default transition-all duration-300 hover:-translate-y-1">
          <span class="text-xs font-bold text-gray-400 uppercase tracking-[0.2em] mb-3 transition-colors group-hover:text-green-400">Destinations</span>
          <p class="text-5xl md:text-6xl font-black text-slate-900 tracking-tighter transition-colors group-hover:text-green-600">
            {{ stats?.totalPlaces.toLocaleString() }}
          </p>
          <span class="text-sm text-gray-500 mt-2 font-medium">등록된 여행지</span>
        </div>

        <!-- 인기 지역 -->
        <div class="flex flex-col items-center justify-center p-6 text-center group cursor-default transition-all duration-300 hover:-translate-y-1">
          <span class="text-xs font-bold text-gray-400 uppercase tracking-[0.2em] mb-3 transition-colors group-hover:text-orange-400">Trending Now</span>
          <p class="text-4xl md:text-5xl font-black text-slate-900 tracking-tight truncate max-w-full px-4 leading-tight transition-colors group-hover:text-orange-600">
            {{ stats?.topRegion || "-" }}
          </p>
          <span class="text-sm text-gray-500 mt-2 font-medium">오늘의 인기 지역</span>
        </div>

      </div>
    </div>
  </div>
</template>
