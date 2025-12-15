<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { Sparkles, RefreshCw, MapPin, TrendingUp } from "lucide-vue-next";
import { useHotPlacesRanking } from "../composables/useHotPlaces";
import HotPlacesStats from "../components/HotPlacesStats.vue";
import CommonMap from "../components/map/CommonMap.vue";

const router = useRouter();

// API에서 핫플레이스 순위 데이터 가져오기 (1시간마다 자동 업데이트)
const { ranking, isLoading, error, refresh } = useHotPlacesRanking(16);

// TOP 6 추출
const topSix = computed(() => ranking.value.slice(0, 6));

// CommonMap용 데이터 변환 (HotPlace -> Attraction 호환)
const mapAttractions = computed(() => {
  return ranking.value.map((place) => ({
    ...place,
    latitude: place.lat,
    longitude: place.lng,
    title: place.name,
    contentTypeId: 12, // 관광지로 통일
    firstImage: place.imageUrl, // 이미지 매핑
  }));
});

const onGetStarted = () => {
  router.push("/planner");
};

const onGoToCommunity = () => {
  router.push("/community");
};

const onPlaceClick = (place: any) => {
  console.log("Selected place:", place);
  // 추후 상세 정보 모달 표시 가능
};
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Hero Header -->
    <div class="text-center mb-8">
      <h1
        class="text-4xl mb-4 bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent font-bold"
      >
        🤖 AI가 추천하는 핫플레이스
      </h1>
      <p class="text-lg text-gray-600">
        TripPick AI가 실시간 데이터를 분석하여 추천하는 인기 여행지를
        확인해보세요
      </p>
    </div>

    <!-- AI 추천 TOP 6 카드 섹션 -->
    <div class="mb-6">
      <div class="flex items-center gap-2 mb-4">
        <Sparkles class="w-5 h-5 text-purple-600" />
        <h2
          class="text-xl bg-gradient-to-r from-purple-600 to-pink-600 bg-clip-text text-transparent font-bold"
        >
          AI 추천 TOP 6
        </h2>
      </div>

      <div v-if="isLoading && ranking.length === 0" class="py-8 text-center">
        <RefreshCw class="w-6 h-6 text-gray-400 animate-spin mx-auto mb-2" />
        <p class="text-sm text-gray-500">AI가 추천 장소를 분석하는 중...</p>
      </div>

      <div v-else-if="error" class="py-8 text-center">
        <p class="text-sm text-red-600 mb-3">{{ error }}</p>
        <button
          @click="refresh"
          class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-9 px-3"
        >
          <RefreshCw class="w-4 h-4 mr-2" />
          다시 시도
        </button>
      </div>

      <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3">
        <div
          v-for="(place, index) in topSix"
          :key="`${place.name}-${index}`"
          class="bg-white rounded-lg border-0 shadow-md overflow-hidden cursor-pointer transition-all hover:scale-105 hover:shadow-lg"
        >
          <div
            class="h-1.5 bg-gradient-to-r"
            :class="
              index === 0
                ? 'from-yellow-400 to-orange-500'
                : index === 1
                ? 'from-gray-400 to-gray-500'
                : index === 2
                ? 'from-amber-600 to-amber-700'
                : 'from-blue-500 to-purple-600'
            "
          ></div>
          <div class="pt-4 pb-3 px-3">
            <div class="flex items-start justify-between mb-2">
              <div
                class="w-8 h-8 rounded-full flex items-center justify-center text-white flex-shrink-0 shadow-sm font-bold text-sm"
                :class="
                  index === 0
                    ? 'bg-gradient-to-br from-yellow-400 to-orange-500'
                    : index === 1
                    ? 'bg-gradient-to-br from-gray-400 to-gray-500'
                    : index === 2
                    ? 'bg-gradient-to-br from-amber-600 to-amber-700'
                    : 'bg-gradient-to-br from-blue-500 to-purple-600'
                "
              >
                {{ index + 1 }}
              </div>
              <div
                v-if="place.previousRank && place.rank"
                class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-transparent"
                :class="
                  place.previousRank - place.rank > 0
                    ? 'bg-green-100 text-green-700'
                    : 'bg-red-100 text-red-700'
                "
              >
                {{
                  place.previousRank - place.rank > 0
                    ? `▲${place.previousRank - place.rank}`
                    : `▼${Math.abs(place.previousRank - place.rank)}`
                }}
              </div>
            </div>

            <div class="mb-2">
              <div class="flex items-center gap-1 mb-1">
                <h3 class="font-semibold text-sm truncate">{{ place.name }}</h3>
                <span v-if="index < 3" class="text-sm">🔥</span>
              </div>
              <div class="flex items-center gap-1 text-xs text-gray-600">
                <MapPin class="w-3 h-3 flex-shrink-0" />
                <p class="truncate">{{ place.location }}</p>
              </div>
            </div>

            <div
              class="bg-gradient-to-r from-blue-50 to-purple-50 rounded-lg p-2 text-center"
            >
              <p
                class="text-xs font-semibold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
              >
                {{ place.count }}개
              </p>
              <p class="text-xs text-gray-500">여행 계획</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Hot Places Map -->
    <div class="mb-8">
      <div
        v-if="isLoading && ranking.length === 0"
        class="h-[600px] bg-gray-100 rounded-lg flex items-center justify-center"
      >
        <div class="text-center">
          <RefreshCw
            class="w-12 h-12 text-gray-400 animate-spin mx-auto mb-2"
          />
          <p class="text-gray-500">핫플레이스 데이터를 불러오는 중...</p>
        </div>
      </div>

      <div
        v-else-if="error"
        class="h-[600px] bg-red-50 rounded-lg flex items-center justify-center"
      >
        <div class="text-center">
          <p class="text-red-600 mb-4">{{ error }}</p>
          <button
            @click="refresh"
            class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-9 px-3"
          >
            <RefreshCw class="w-4 h-4 mr-2" />
            다시 시도
          </button>
        </div>
      </div>

      <div
        v-else
        class="h-[600px] bg-white rounded-lg shadow-lg overflow-hidden border border-gray-100 relative"
      >
        <CommonMap
          :attractions="mapAttractions"
          :places="[]"
        />
      </div>
    </div>

    <!-- 실시간 통계 TOP 5 -->
    <div class="mb-8">
      <div class="flex items-center gap-2 mb-4">
        <TrendingUp class="w-6 h-6 text-blue-600" />
        <h2
          class="text-2xl bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent font-bold"
        >
          실시간 통계
        </h2>
      </div>
      <HotPlacesStats :limit="5" />
    </div>

    <!-- Call to Action -->
    <div
      class="mt-12 text-center p-8 rounded-2xl bg-gradient-to-r from-blue-500 to-purple-600 text-white"
    >
      <h2 class="text-3xl mb-4 font-bold">
        나만의 여행 계획을 만들어보세요! ✈️
      </h2>
      <p class="text-lg mb-6 opacity-90">
        AI 추천 인기 여행지를 참고하여 완벽한 여행 계획을 세워보세요
      </p>
      <div class="flex gap-4 justify-center flex-wrap">
        <button
          class="px-6 py-3 bg-white text-purple-600 rounded-lg hover:shadow-lg transition-all font-semibold"
          @click="onGetStarted"
        >
          여행 계획 만들기
        </button>
        <button
          class="px-6 py-3 bg-transparent border-2 border-white text-white rounded-lg hover:bg-white/10 transition-all font-semibold"
          @click="onGoToCommunity"
        >
          다른 사람의 계획 구경하기
        </button>
      </div>
    </div>
  </div>
</template>
