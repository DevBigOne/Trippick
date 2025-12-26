<script setup lang="ts">
import { useHotPlacesRanking } from "../../composables/useHotPlaces";
import { MapPin, ArrowRight, Star } from "lucide-vue-next";

// 상위 10개 장소 조회 (리스트용으로 넉넉히)
const { ranking, isLoading } = useHotPlacesRanking(10);

// 이벤트 및 프롭스 정의
const emit = defineEmits<{
  (e: 'place-click', place: any): void;
}>();

const props = defineProps<{
  selectedPlaceId?: number | null;
  layout?: 'grid' | 'list'; // 추가: 그리드형 또는 리스트형 선택
}>();

const handlePlaceClick = (place: any) => {
  emit('place-click', place);
};

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src = 'https://images.unsplash.com/photo-1549141044-8da78d067b45?q=80&w=1000&auto=format&fit=crop';
};

const getEmoji = (contentTypeId: number) => {
  const emojis: Record<number, string> = {
    12: '🏰', // 관광지
    14: '🎨', // 문화시설
    15: '🎉', // 축제
    25: '🗺️', // 여행코스
    28: '🛹', // 레포츠
    32: '🏨', // 숙박
    38: '🛍️', // 쇼핑
    39: '🍽️', // 음식점
  };
  return emojis[contentTypeId] || '📍';
};
</script>

<template>
  <!-- 1. 리스트 레이아웃 (지도 사이드바용) -->
  <div v-if="layout === 'list'" class="w-full">
    <div v-if="isLoading" class="space-y-4">
      <div v-for="i in 5" :key="i" class="h-24 bg-white rounded-2xl animate-pulse border border-slate-100"></div>
    </div>
    <div v-else class="space-y-3">
      <div
        v-for="(place, index) in ranking"
        :key="place.attractionId"
        @click="handlePlaceClick(place)"
        class="group flex items-center gap-4 p-3 bg-white rounded-2xl border border-slate-100 cursor-pointer transition-all duration-300 hover:shadow-lg hover:border-blue-200 relative overflow-hidden"
        :class="{ 'ring-2 ring-blue-500 border-transparent shadow-xl bg-blue-50/30': selectedPlaceId === place.attractionId }"
      >
        <!-- 순위 번호 (지도 마커와 색상 일치: 금, 은, 동) -->
        <div 
          class="w-10 h-10 shrink-0 flex items-center justify-center rounded-xl font-black text-base shadow-sm border-2 border-white"
          :class="{
            'bg-amber-400 text-amber-950 shadow-amber-100': index === 0,
            'bg-slate-300 text-slate-900 shadow-slate-100': index === 1,
            'bg-orange-500 text-white shadow-orange-100': index === 2,
            'bg-slate-100 text-slate-400': index > 2
          }"
        >
          {{ index + 1 }}
        </div>

        <!-- 이미지 -->
        <div class="w-16 h-16 rounded-xl overflow-hidden shrink-0 bg-slate-100 border border-slate-50">
          <img
            :src="place.firstImage || 'https://images.unsplash.com/photo-1549141044-8da78d067b45?q=80&w=1000&auto=format&fit=crop'"
            class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500"
            @error="handleImageError"
          />
        </div>

        <!-- 정보 -->
        <div class="flex-1 min-w-0">
          <div class="flex items-center gap-2 mb-1">
            <h4 class="text-lg font-black text-slate-900 truncate group-hover:text-blue-600 transition-colors tracking-tight">
              {{ place.title }}
            </h4>
          </div>
          <div class="flex items-center gap-1.5 text-sm text-slate-400 font-bold">
            <div class="flex items-center justify-center w-5 h-5 bg-slate-100 rounded-md">
              <MapPin class="w-3 h-3 text-slate-500" />
            </div>
            <span class="truncate">{{ place.addr1 }}</span>
          </div>
        </div>

        <!-- 상세 아이콘 (옵션) -->
        <div class="mr-2 transform translate-x-2 opacity-0 group-hover:opacity-100 group-hover:translate-x-0 transition-all duration-300">
          <div class="w-10 h-10 bg-blue-50 rounded-full flex items-center justify-center">
            <ArrowRight class="w-5 h-5 text-blue-600" />
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 2. 기본 그리드 레이아웃 (기존 스타일 유지) -->
  <div v-else class="py-16 bg-white">
    <div class="container mx-auto px-4">
      <!-- 섹션 헤더 -->
      <div class="text-center mb-16">
        <span class="inline-block py-1 px-3 rounded-full bg-orange-50 text-orange-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4">
          Hot Spots
        </span>
        <h2 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter">
          인기 급상승 핫플레이스
        </h2>
        <p class="text-lg text-slate-500 font-medium break-keep">
          지금 가장 많은 여행자들이 선택한 장소들입니다
        </p>
      </div>

      <!-- 로딩 상태 -->
      <div v-if="isLoading" class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div v-for="i in 8" :key="i" class="aspect-[4/5] bg-gray-100 rounded-xl animate-pulse"></div>
      </div>

      <!-- 그리드 레이아웃 -->
      <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        <div
          v-for="(place, index) in ranking"
          :key="place.attractionId"
          @click.stop="handlePlaceClick(place)"
          class="group relative aspect-[3/4] rounded-2xl overflow-hidden cursor-pointer isolate transition-all duration-300"
          :class="{ 'ring-4 ring-blue-500 ring-offset-2 scale-[1.02] z-10 shadow-2xl': selectedPlaceId === place.attractionId }"
        >
          <!-- 배경 이미지 -->
          <img
            :src="place.firstImage || 'https://images.unsplash.com/photo-1549141044-8da78d067b45?q=80&w=1000&auto=format&fit=crop'"
            :alt="place.title"
            class="absolute inset-0 w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
            @error="handleImageError"
          />

          <!-- 그래디언트 오버레이 -->
          <div class="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent opacity-80 group-hover:opacity-90 transition-opacity"></div>

          <!-- 순위 배지 -->
          <div
            class="absolute top-4 left-4 w-8 h-8 flex items-center justify-center rounded-full font-bold text-white text-sm backdrop-blur-md"
            :class="index < 3 ? 'bg-orange-500' : 'bg-black/40'"
          >
            {{ index + 1 }}
          </div>

          <!-- 콘텐츠 -->
          <div class="absolute bottom-0 left-0 right-0 p-6 transform translate-y-2 group-hover:translate-y-0 transition-transform duration-300">
            <div class="flex items-center gap-1 text-gray-300 text-xs mb-1">
              <MapPin class="w-3 h-3" />
              {{ place.addr1?.split(" ")[0] || "대한민국" }}
            </div>
            <h3 class="text-xl font-bold text-white mb-2 leading-tight">{{ place.title }}</h3>
            <p class="text-sm text-gray-300 line-clamp-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300 delay-100">
              {{ place.addr1 }}
            </p>
          </div>
        </div>
      </div>

      <!-- Footer CTA -->
      <div class="mt-12 text-center">
        <router-link 
          to="/community"
          class="inline-flex items-center gap-2 px-6 py-3 rounded-full border border-gray-200 text-gray-600 font-medium hover:bg-gray-50 transition-colors"
        >
          모든 여행지 둘러보기
          <ArrowRight class="w-4 h-4" />
        </router-link>
      </div>

        </div>
      </div>
    </template>
