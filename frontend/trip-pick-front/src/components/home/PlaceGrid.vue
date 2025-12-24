<script setup lang="ts">
import { useHotPlacesRanking } from "../../composables/useHotPlaces";
import { MapPin, ArrowRight } from "lucide-vue-next";

// 상위 8개 장소 조회
const { ranking, isLoading } = useHotPlacesRanking(8);

// 이벤트 정의
const emit = defineEmits<{
  (e: 'place-click', place: any): void;
}>();

const props = defineProps<{
  selectedPlaceId?: number | null;
}>();

const handlePlaceClick = (place: any) => {
  emit('place-click', place);
};

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src = 'https://images.unsplash.com/photo-1549141044-8da78d067b45?q=80&w=1000&auto=format&fit=crop';
};
</script>

<template>
  <div class="py-16 bg-white">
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
