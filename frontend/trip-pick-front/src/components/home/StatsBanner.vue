<script setup lang="ts">
import { useHotPlacesStats } from "../../composables/useHotPlaces";
import { TrendingUp, MapPin, FileText, Users } from "lucide-vue-next";

// 실제 데이터를 가져오기 위해 기존 컴포저블 사용
const { stats, isLoading, error } = useHotPlacesStats();
</script>

<template>
  <div class="w-full bg-white border-b border-gray-100 relative z-20 -mt-4 rounded-t-3xl shadow-[0_-4px_20px_rgba(0,0,0,0.05)]">
    <div class="container mx-auto px-4 py-8">
      <!-- 로딩 상태 -->
      <div v-if="isLoading && !stats" class="flex justify-center py-4">
        <div class="animate-pulse flex gap-8">
          <div class="h-10 w-32 bg-gray-100 rounded"></div>
          <div class="h-10 w-32 bg-gray-100 rounded"></div>
          <div class="h-10 w-32 bg-gray-100 rounded"></div>
        </div>
      </div>

      <!-- 에러 상태 (우아한 처리) -->
      <div v-else-if="error" class="text-center text-gray-400 text-sm py-2">
        실시간 통계를 불러오는 중입니다...
      </div>

      <!-- 데이터 표시 -->
      <div v-else class="grid grid-cols-1 md:grid-cols-3 gap-8 divide-y md:divide-y-0 md:divide-x divide-gray-100">

        <!-- 누적 여행 계획 -->
        <div class="flex flex-col items-center justify-center p-4 group cursor-default">
          <div class="flex items-center gap-2 mb-2 text-gray-500 group-hover:text-blue-600 transition-colors">
            <FileText class="w-5 h-5" />
            <span class="font-medium">누적 여행 계획</span>
          </div>
          <p class="text-4xl font-extrabold text-gray-900 tracking-tight">
            {{ stats?.totalPlans.toLocaleString() }}
            <span class="text-lg font-medium text-gray-400">개</span>
          </p>
        </div>

        <!-- 등록된 여행지 -->
        <div class="flex flex-col items-center justify-center p-4 group cursor-default">
          <div class="flex items-center gap-2 mb-2 text-gray-500 group-hover:text-green-600 transition-colors">
            <MapPin class="w-5 h-5" />
            <span class="font-medium">등록된 여행지</span>
          </div>
          <p class="text-4xl font-extrabold text-gray-900 tracking-tight">
            {{ stats?.totalPlaces.toLocaleString() }}
            <span class="text-lg font-medium text-gray-400">곳</span>
          </p>
        </div>

        <!-- 인기 지역 -->
        <div class="flex flex-col items-center justify-center p-4 group cursor-default">
          <div class="flex items-center gap-2 mb-2 text-gray-500 group-hover:text-orange-600 transition-colors">
            <TrendingUp class="w-5 h-5" />
            <span class="font-medium">오늘의 인기 지역</span>
          </div>
          <p class="text-3xl font-extrabold text-gray-900 tracking-tight truncate max-w-full px-4">
            {{ stats?.topRegion || "집계 중" }}
          </p>
        </div>

      </div>
    </div>
  </div>
</template>
