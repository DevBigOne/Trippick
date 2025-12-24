<script setup lang="ts">
import HeroSection from "../components/home/HeroSection.vue";
import StatsBanner from "../components/home/StatsBanner.vue";
import PlanCarousel from "../components/home/PlanCarousel.vue";
import PlaceGrid from "../components/home/PlaceGrid.vue";
import CommonMap from "../components/map/CommonMap.vue"; // Map Re-integration
import { useHotPlacesRanking } from "../composables/useHotPlaces";
import { getTravelPlanDetail } from "../api/planner"; // Import for fetching plan details
import { computed, ref, nextTick } from "vue";
import { MapPin } from "lucide-vue-next";

// 핫플레이스(지도용) 가져오기
const { ranking: hotPlaces, isLoading } = useHotPlacesRanking(20); // 지도 밀집도를 위해 상위 20개 조회

const mapAttractions = computed(() => {
  return hotPlaces.value.map((place, index) => ({
    ...place,
    id: place.attractionId, // CommonMap은 'id'를 기대함
    contentId: place.attractionId,
    latitude: place.latitude,
    longitude: place.longitude,
    title: place.title,
    contentTypeId: place.contentTypeId,
    firstImage: place.firstImage,
    addr1: place.addr1,
    rank: index + 1, // 순위 정보 추가 (1부터 시작)
  }));
});

// 지도 포커싱 로직
const mapRef = ref<any>(null); // CommonMap 자식 컴포넌트 Ref
const mapSectionRef = ref<HTMLElement | null>(null); // 지도 섹션 DOM Ref
const selectedPlanPlaces = ref<any[]>([]); // 선택된 계획의 경로(Place) 목록

// 포커스 상태 관리
const focusedId = ref<number | string | null>(null);
const focusedType = ref<'plan' | 'place' | null>(null);

const scrollToMap = () => {
  if (mapSectionRef.value) {
    mapSectionRef.value.scrollIntoView({ behavior: "smooth", block: "center" });
  }
};

// "핫플레이스" 클릭 핸들러 (Toggle Logic)
const handleFocusPlace = async (place: any) => {
  // 이미 선택된 장소를 다시 클릭하면 선택 해제
  if (focusedType.value === 'place' && focusedId.value === place.attractionId) {
    handleMapClick();
    return;
  }

  focusedType.value = 'place';
  focusedId.value = place.attractionId;

  scrollToMap();
  // 이전 계획 경로가 있다면 제거하여 혼란 방지
  selectedPlanPlaces.value = [];

  // 지도 위 마커 선택
  await nextTick();
  if (mapRef.value) {
    mapRef.value.selectMarker(place.attractionId);
  }
};

// "지금 뜨는 여행 계획" 클릭 핸들러 (Toggle Logic)
const handlePlanFocus = async (plan: any) => {
  // 이미 선택된 계획을 다시 클릭하면 선택 해제
  if (focusedType.value === 'plan' && focusedId.value === plan.id) {
    handleMapClick();
    return;
  }

  focusedType.value = 'plan';
  focusedId.value = plan.id;

  // 지도로 스크롤
  scrollToMap();

  try {
    // 전체 계획 상세 정보(좌표/장소 포함) 조회
    // plan.id를 사용한다고 가정
    const response = await getTravelPlanDetail(String(plan.id));
    const fullPlan = response.data; // Axios 응답 래퍼

    if (fullPlan && fullPlan.days) {
      // CommonMap을 위해 days에서 장소들을 평탄화(Flatten)
      const placesList: any[] = [];
      fullPlan.days.forEach((day: any) => {
        if (day.places) {
          day.places.forEach((p: any, idx: number) => {
            placesList.push({
              ...p,
              dayIndex: day.dayNumber - 1, // CommonMap은 0-based index 색상 사용
              orderIndex: idx,
              // 좌표가 숫자인지 확인
              latitude: Number(p.latitude),
              longitude: Number(p.longitude),
            });
          });
        }
      });
      selectedPlanPlaces.value = placesList;

      // 계획 선택 시, 지도 줌 레벨 조정은 CommonMap이 places prop 변경을 감지하여
      // 자동으로 bounds를 맞추도록 되어 있으면 좋지만, 현재 로직을 확인해야 함.
      // CommonMap.vue의 updatePlanMarkers에서 bounds를 맞추는 로직이 있음 (line 207).
      // 따라서 별도의 줌 컨트롤 호출은 필요 없음.
    }
  } catch (err) {
    console.error("Failed to load plan details for map", err);
  }
};

// 지도 클릭(배경) 핸들러 -> 줌 초기화 및 선택 해제
const handleMapClick = () => {
  focusedId.value = null;
  focusedType.value = null;
  selectedPlanPlaces.value = []; // 계획 경로 제거

  if (mapRef.value) {
    mapRef.value.resetView();
  }
};
</script>

<template>
  <div class="min-h-screen bg-white">
    <!-- Hero Section -->
    <HeroSection />

    <!-- Live Stats -->
    <div @click="handleMapClick">
      <StatsBanner />
    </div>

    <!-- Hot Plans -->
    <div @click.stop>
      <PlanCarousel
        @plan-click="handlePlanFocus"
        :selected-plan-id="focusedType === 'plan' ? (focusedId as number) : null"
      />
    </div>

    <!-- Map Section -->
    <section ref="mapSectionRef" class="py-24 bg-white" @click.stop>
      <div class="container mx-auto px-4">
        <div class="text-center mb-16 fade-in-up">
          <span class="inline-block py-1 px-3 rounded-full bg-blue-50 text-blue-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4">
            Discovery
          </span>
          <h2 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter flex items-center justify-center gap-3">
            <MapPin class="w-10 h-10 text-blue-600" />
            지도에서 핫플 찾기
          </h2>
          <p class="text-lg text-slate-500 font-medium max-w-2xl mx-auto break-keep leading-relaxed">
            지도로 보면 더 설레는 인기 여행지들, <br class="hidden md:block" /> 
            전 세계 여행자들이 주목하는 지금 가장 핫한 장소들을 확인해보세요.
          </p>
        </div>

        <div class="w-full h-[600px] rounded-2xl overflow-hidden shadow-lg border border-gray-200 relative">
          <!-- Loading State for Map -->
          <div v-if="isLoading && mapAttractions.length === 0" class="absolute inset-0 bg-gray-100 animate-pulse flex items-center justify-center text-gray-400">
            지도를 불러오는 중입니다...
          </div>

          <CommonMap
            v-else
            ref="mapRef"
            :attractions="focusedType === 'plan' ? [] : mapAttractions"
            :places="selectedPlanPlaces"
          />
        </div>
      </div>
    </section>

    <!-- 4. Hot Places (Discovery) -->
    <PlaceGrid
      @place-click="handleFocusPlace"
      :selected-place-id="focusedType === 'place' ? (focusedId as number) : null"
    />

    <!-- 5. Bottom CTA (Conversion) -->
    <section class="py-20 bg-gray-50">
      <div class="container mx-auto px-4">
        <div class="relative bg-slate-900 rounded-[2rem] p-12 md:p-20 overflow-hidden shadow-2xl">
          <!-- Background decorative elements -->
          <div class="absolute top-0 right-0 w-64 h-64 bg-blue-600/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
          <div class="absolute bottom-0 left-0 w-64 h-64 bg-purple-600/20 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2"></div>

          <div class="relative z-10 text-center text-white max-w-4xl mx-auto">
            <h2 class="text-3xl md:text-5xl font-bold mb-6 tracking-tight leading-tight break-keep">
              나만의 여행을 시작할 준비가 되셨나요?
            </h2>
            <p class="text-lg md:text-xl text-gray-400 mb-10 leading-relaxed">
              수천 명의 여행자가 공유한 실전 코스를 확인하고, <br class="hidden md:block" />
              당신만의 특별한 일정을 직접 계획해보세요.
            </p>
            <router-link
              to="/planner/new"
              class="inline-block px-10 py-4 bg-white/10 backdrop-blur-md border border-white/20 text-white rounded-full font-bold text-lg hover:bg-white hover:text-slate-900 transform hover:-translate-y-1 transition-all duration-300 shadow-2xl"
            >
              지금 무료로 시작하기
            </router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>