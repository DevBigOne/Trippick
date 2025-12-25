<script setup lang="ts">
import HeroSection from "../components/home/HeroSection.vue";
import StatsBanner from "../components/home/StatsBanner.vue";
import PlanCarousel from "../components/home/PlanCarousel.vue";
import PlaceGrid from "../components/home/PlaceGrid.vue";
import CommonMap from "../components/map/CommonMap.vue";
import { useHotPlacesRanking } from "../composables/useHotPlaces";
import { getTravelPlanDetail } from "../api/planner";
import { computed, ref, nextTick, onMounted, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { MapPin, ArrowUp } from "lucide-vue-next";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();
const router = useRouter();
const emit = defineEmits(["navigate"]);
// 핫플레이스(지도용) 가져오기
const { ranking: hotPlaces, isLoading } = useHotPlacesRanking(20);

const mapAttractions = computed(() => {
  return hotPlaces.value.map((place, index) => ({
    ...place,
    id: place.attractionId,
    contentId: place.attractionId,
    latitude: place.latitude,
    longitude: place.longitude,
    title: place.title,
    contentTypeId: place.contentTypeId,
    firstImage: place.firstImage,
    addr1: place.addr1,
    rank: index + 1,
  }));
});

// 지도 포커싱 로직
const mapRef = ref<any>(null);
const mapSectionRef = ref<HTMLElement | null>(null);
const selectedPlanPlaces = ref<any[]>([]);

// 포커스 상태 관리
const focusedId = ref<number | string | null>(null);
const focusedType = ref<'plan' | 'place' | null>(null);

const scrollToMap = () => {
  if (mapSectionRef.value) {
    mapSectionRef.value.scrollIntoView({ behavior: "smooth", block: "center" });
  }
};

// "핫플레이스" 클릭 핸들러
const handleFocusPlace = async (place: any) => {
  if (focusedType.value === 'place' && focusedId.value === place.attractionId) {
    handleMapClick();
    return;
  }

  focusedType.value = 'place';
  focusedId.value = place.attractionId;

  scrollToMap();
  selectedPlanPlaces.value = [];

  await nextTick();
  if (mapRef.value) {
    mapRef.value.selectMarker(place.attractionId);
  }
};

// "지금 뜨는 여행 계획" 클릭 핸들러
const handlePlanFocus = async (plan: any) => {
  if (focusedType.value === 'plan' && focusedId.value === plan.id) {
    handleMapClick();
    return;
  }

  focusedType.value = 'plan';
  focusedId.value = plan.id;

  scrollToMap();

  try {
    const response = await getTravelPlanDetail(String(plan.id));
    const fullPlan = response.data;

    if (fullPlan && fullPlan.days) {
      const placesList: any[] = [];
      fullPlan.days.forEach((day: any) => {
        if (day.places) {
          day.places.forEach((p: any, idx: number) => {
            placesList.push({
              ...p,
              dayIndex: day.dayNumber - 1,
              orderIndex: idx,
              latitude: Number(p.latitude),
              longitude: Number(p.longitude),
            });
          });
        }
      });
      selectedPlanPlaces.value = placesList;
    }
  } catch (err) {
    console.error("Failed to load plan details for map", err);
  }
};

// 지도 클릭(배경) 핸들러
const handleMapClick = () => {
  focusedId.value = null;
  focusedType.value = null;
  selectedPlanPlaces.value = [];

  if (mapRef.value) {
    mapRef.value.resetView();
  }
};

// Scroll to Top Logic
const showScrollTop = ref(false);
const checkScroll = () => {
  showScrollTop.value = window.scrollY > 500;
};

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

const handleStartForFree = () => {
  if (userStore.isLoggedIn) {
    router.push("/planner/create");
  } else {
    emit("navigate", "login");
  }
};

onMounted(() => {
  window.addEventListener("scroll", checkScroll);
});

onUnmounted(() => {
  window.removeEventListener("scroll", checkScroll);
});
</script>

<template>
  <div class="min-h-screen bg-white">
    <!-- Hero Section -->
    <HeroSection @navigate="$emit('navigate', $event)" />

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

    <!-- Hot Places Split View (Map + List) -->
    <section class="py-24 bg-white overflow-hidden">
      <div class="max-w-[1600px] mx-auto px-4">
        <div class="mb-16 text-center lg:text-left px-4 no-select">
          <span class="inline-block py-1 px-3 rounded-full bg-rose-50 text-rose-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4">
            Hot Spots
          </span>
          <h2 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter">
            인기 급상승 핫플레이스
          </h2>
          <p class="text-lg text-slate-500 font-medium max-w-2xl break-keep leading-relaxed">
            지금 가장 핫한 장소들을 지도에서 한눈에 확인하고, 실시간 랭킹을 탐색해보세요.
          </p>
        </div>

        <div class="flex flex-col lg:flex-row bg-white rounded-[2.5rem] shadow-2xl border border-slate-100 overflow-hidden h-[850px]">
          <!-- Left: Ranking List (Scrollable) -->
          <div class="w-full lg:w-[400px] xl:w-[450px] flex flex-col border-r border-slate-100 bg-slate-50/30">
            <div class="p-8 border-b border-slate-100 bg-white text-center">
              <h3 class="text-3xl font-black text-slate-900 tracking-tighter">실시간 랭킹</h3>
            </div>
            <div class="flex-1 overflow-y-auto scrollbar-hide p-4 space-y-3">
              <PlaceGrid 
                layout="list"
                @place-click="handleFocusPlace"
                :selected-place-id="focusedType === 'place' ? (focusedId as number) : null"
              />
            </div>
          </div>

          <!-- Right: Map -->
          <div ref="mapSectionRef" class="flex-1 relative bg-slate-100" @click.stop>
            <div v-if="isLoading && mapAttractions.length === 0" class="absolute inset-0 bg-slate-50/50 backdrop-blur-sm z-10 flex items-center justify-center">
              <div class="flex flex-col items-center">
                <div class="w-12 h-12 border-4 border-blue-100 border-t-blue-600 rounded-full animate-spin"></div>
                <p class="mt-4 text-slate-400 font-bold text-sm uppercase tracking-widest">Loading Map...</p>
              </div>
            </div>

            <CommonMap
              ref="mapRef"
              :attractions="focusedType === 'plan' ? [] : mapAttractions"
              :places="selectedPlanPlaces"
              class="w-full h-full"
            />
          </div>
        </div>
      </div>
    </section>

    <!-- 5. Bottom CTA (Conversion) -->
    <section class="py-20 bg-gray-50">
      <div class="container mx-auto px-4">
        <div class="relative bg-slate-900 rounded-[2rem] p-12 md:p-20 overflow-hidden shadow-2xl">
          <div class="absolute top-0 right-0 w-64 h-64 bg-blue-600/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
          <div class="absolute bottom-0 left-0 w-64 h-64 bg-purple-600/20 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2"></div>

          <div class="relative z-10 text-center text-white max-w-5xl mx-auto no-select">
            <h2 class="text-3xl md:text-5xl font-black mb-10 tracking-tight leading-tight break-keep no-select">
              나만의 여행을 <span class="text-sky-400 relative inline-block mx-1">
                Pick
                <svg class="absolute w-full h-3 -bottom-2 left-0 text-sky-400/50" viewBox="0 0 100 10" preserveAspectRatio="none">
                  <path d="M0 5 Q 50 10 100 5" stroke="currentColor" stroke-width="8" fill="none" />
                </svg>
              </span>하실 준비가 되셨나요?
            </h2>
            <p class="text-lg md:text-xl text-gray-400 mb-10 leading-relaxed no-select">
              수천 명의 여행자가 공유한 실전 코스를 확인하고, 당신만의 특별한 일정을 <span class="text-sky-400 font-black">AI</span>로 계획해보세요.
            </p>
            <button
              @click="handleStartForFree"
              class="inline-block px-10 py-4 bg-white/10 backdrop-blur-md border border-white/20 text-white rounded-full font-bold text-lg hover:bg-white hover:text-slate-900 transform hover:-translate-y-1 transition-all duration-300 shadow-2xl"
            >
              지금 무료로 시작하기
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- Scroll to Top Button -->
    <transition
      enter-active-class="transition duration-300 ease-out"
      enter-from-class="translate-y-10 opacity-0"
      enter-to-class="translate-y-0 opacity-100"
      leave-active-class="transition duration-200 ease-in"
      leave-from-class="translate-y-0 opacity-100"
      leave-to-class="translate-y-10 opacity-0"
    >
      <button
        v-if="showScrollTop"
        @click="scrollToTop"
        class="fixed bottom-8 right-8 z-50 w-14 h-14 bg-white border border-slate-100 rounded-full shadow-2xl flex items-center justify-center text-slate-900 hover:bg-slate-900 hover:text-white hover:-translate-y-1 transition-all duration-300 group"
        title="맨 위로"
      >
        <ArrowUp class="w-6 h-6 group-hover:animate-bounce" />
      </button>
    </transition>
  </div>
</template>
