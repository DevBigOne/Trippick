```vue
<script setup lang="ts">
// --- Imports ------------------------------------------
import { ref, computed, onMounted, onUnmounted, watch } from "vue";
import { useRoute } from "vue-router";
import {
  Plus,
  Trash2,
  Calendar,
  Image as ImageIcon,
  Upload,
  Menu,
  ChevronLeft,
  ChevronDown,
  ChevronUp,
  List,
  ArrowUp,
  ArrowDown,
} from "lucide-vue-next";
import KakaoMap from "../../components/map/KakaoMap.vue";
import AttractionSearchForm from "../../components/map/AttractionSearchForm.vue";
import PlaceBlock from "../../components/PlaceBlock.vue";
import PlaceDetailModal from "../../components/planner/PlaceDetailModal.vue"; // Import Modal
import TagSelector from "../../components/TagSelector.vue";
import VueDraggable from "vuedraggable";
import type { Place, TravelPlan } from "../../types/planner";
import { listAttractions } from "../../api/attraction";

// --- Route Setup --------------------------------------
const route = useRoute();
const planId = route.params.id as string;
const isNew = planId === "new";

// --- Helper Functions ---------------------------------
const getToday = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(
    2,
    "0"
  )}-${String(d.getDate()).padStart(2, "0")}`;
};

const calculateDate = (startDate: string, dayOffset: number) => {
  const date = new Date(startDate);
  date.setDate(date.getDate() + dayOffset);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

// --- State Management --------------------------------
// [UI State]
const isLeftPanelOpen = ref(true); // 좌측 패널(일정) 토글
const isRightPanelOpen = ref(true); // 우측 패널(검색) 토글
const isMobile = ref(false); // 모바일 화면 감지

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768; // Tailwind md 브레이크포인트 기준
};

// 모바일 전환 시 패널 자동 닫기
watch(isMobile, (newVal) => {
  if (newVal) {
    // 모바일: 지도를 보여주기 위해 양쪽 패널 닫기
    isLeftPanelOpen.value = false;
    isRightPanelOpen.value = false;
  }
});

// 여행 계획 전체 데이터
const plan = ref<TravelPlan>({
  title: "",
  description: "",
  totalCost: 0,
  tags: [],
  days: [
    {
      dayNumber: 1,
      date: getToday(),
      title: "Day 1",
      places: [],
      isCollapsed: false,
    },
  ],
});

onMounted(() => {
  checkMobile();
  window.addEventListener("resize", checkMobile);

  if (!isNew) {
    plan.value.title = "제주도 가족 여행 🏖️";
    plan.value.tags = ["제주도", "가족여행", "힐링"];
    plan.value.days = [
      {
        dayNumber: 1,
        date: getToday(),
        title: "Day 1",
        places: [],
        isCollapsed: false,
      },
    ];
  }

  // (선택사항) ID가 존재하면 계획 데이터 불러오기
  if (!isNew) {
    // 기존 isNew 플래그 사용
    console.log("Edit mode for plan:", planId);
  }
});

onUnmounted(() => {
  window.removeEventListener("resize", checkMobile);
});

// --- Scroll Helpers ---
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

const scrollToBottom = () => {
  window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
};

const searchResults = ref<any[]>([]);
const thumbnailUrl = ref("");
const thumbnailFile = ref<File | null>(null);

// --- Modal State ---
const isDetailModalOpen = ref(false);
const targetPlaceForModal = ref<any>(null);
// [State]
const targetDayIndex = ref(0); // 현재 선택된 Day
const isEditingMode = ref(false);
const editingDayIndex = ref(-1);
const editingPlaceIndex = ref(-1);
const currentFocusIndex = ref<number | null>(null); // 포커스된 Day (null: 전체)
const drag = ref(false); // 드래그 상태 관리

// [Computed] 지도 표시 데이터 가공
const mapPlaces = computed(() => {
  return plan.value.days.flatMap((day, index) =>
    day.places.map((place) => ({
      ...place,
      dayNumber: day.dayNumber,
      dayTitle: day.title,
      dayIndex: index, // 색상 구분용 인덱스
    }))
  );
});

// --- Methods ----------------------------------------
// [Search Logic]
const handleSearch = async (params: any) => {
  try {
    const { data } = await listAttractions(params);
    if (data.status === "success") {
      searchResults.value = data.data.map((item: any) => ({
        no: item.no,
        title: item.title,
        latitude: item.latitude,
        longitude: item.longitude,
        addr1: item.addr1,
        firstImage: item.firstImage1,
        contentTypeId: item.contentTypeId,
      }));
      isRightPanelOpen.value = true; // 검색 결과 시 패널 열기
    }
  } catch (error) {
    console.error("관광지 검색 실패:", error);
    alert("검색 실패");
  }
};

// [Plan Logic]
const recalculateDates = () => {
  plan.value.days.forEach((day, index) => {
    day.dayNumber = index + 1;
    if (day.title.startsWith("Day ")) {
      day.title = `Day ${index + 1}`;
    }
  });
};

const addDay = () => {
  if (plan.value.days.length === 0) {
    plan.value.days.push({
      dayNumber: 1,
      date: getToday(),
      title: "Day 1",
      places: [],
      isCollapsed: false,
    });
    return;
  }
  const lastDay = plan.value.days[plan.value.days.length - 1];
  const lastDate = lastDay?.date ?? getToday();
  const nextDate = calculateDate(lastDate, 1);
  const nextDayNum = plan.value.days.length + 1;

  plan.value.days.push({
    dayNumber: nextDayNum,
    date: nextDate,
    title: `Day ${nextDayNum}`,
    places: [],
    isCollapsed: false,
  });
};

const deleteDay = (index: number) => {
  const targetDay = plan.value.days[index];
  if (targetDay && confirm(`${targetDay.title} 삭제하시겠습니까?`)) {
    plan.value.days.splice(index, 1);
    recalculateDates();
  }
};

// [Focus Mode] 지도 포커스 토글
const toggleFocus = (dayIndex: number) => {
  if (currentFocusIndex.value === dayIndex) {
    currentFocusIndex.value = null; // 이미 선택된 Day면 포커스 해제
  } else {
    currentFocusIndex.value = dayIndex; // 해당 Day 포커스 (나머지 숨김)
  }
};

// [Modal] 장소 추가 모달 열기
const openAddModal = (place: any) => {
  isEditingMode.value = false;
  targetPlaceForModal.value = place;
  isDetailModalOpen.value = true;
};

// 장소 클릭 시 모달 열기 (Update Mode)
const openEditModal = (place: Place, dayIdx: number, placeIdx: number) => {
  isEditingMode.value = true;
  editingDayIndex.value = dayIdx;
  editingPlaceIndex.value = placeIdx;
  // 수정 취소 시 반응형 변이가 직접 일어나지 않도록 복제본 사용
  targetPlaceForModal.value = { ...place };
  isDetailModalOpen.value = true;
};

// 모달에서 저장 클릭 시 실제 리스트에 추가 또는 수정
const handleModalSave = (enrichedPlace: any) => {
  if (isEditingMode.value) {
    // [UPDATE]
    const day = plan.value.days[editingDayIndex.value];
    const targetPlace = day?.places[editingPlaceIndex.value];
    if (day && targetPlace) {
      Object.assign(targetPlace, {
        memo: enrichedPlace.memo,
        cost: enrichedPlace.cost,
        tags: enrichedPlace.tags,
      });
    }
  } else {
    // [CREATE]
    // 모달에서 선택한 Day 또는 현재 타겟 Day 사용
    const destinationDayIndex =
      enrichedPlace.targetDayIndex !== undefined
        ? Number(enrichedPlace.targetDayIndex)
        : targetDayIndex.value;

    if (plan.value.days[destinationDayIndex]) {
      const newPlace: Place = {
        id: Date.now().toString(),
        kakaoId: enrichedPlace.kakaoId || enrichedPlace.no,
        name: enrichedPlace.name || enrichedPlace.title,
        contentTypeId: enrichedPlace.contentTypeId || 12,
        address: enrichedPlace.address || enrichedPlace.addr1,
        latitude: Number(
          enrichedPlace.latitude || enrichedPlace.y || enrichedPlace.mapy
        ),
        longitude: Number(
          enrichedPlace.longitude || enrichedPlace.x || enrichedPlace.mapx
        ),
        imageUrl:
          enrichedPlace.imageUrl ||
          enrichedPlace.firstImage ||
          enrichedPlace.first_image,
        memo: enrichedPlace.memo || "",
        cost: enrichedPlace.cost || 0,
        tags: enrichedPlace.tags || [],
      };
      plan.value.days[destinationDayIndex].places.push(newPlace);
      if (!isLeftPanelOpen.value) isLeftPanelOpen.value = true;
    }
  }

  // 초기화
  isDetailModalOpen.value = false;
  targetPlaceForModal.value = null;
  isEditingMode.value = false;
  editingDayIndex.value = -1;
  editingPlaceIndex.value = -1;
};

const deletePlace = (dayIndex: number, placeId: string) => {
  const dayPlan = plan.value.days[dayIndex];
  if (!dayPlan) return;
  dayPlan.places = dayPlan.places.filter((p) => p.id !== placeId);
};

// [UI/Image Logic]
const handleImageUpload = (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (file) {
    if (file.size > 5 * 1024 * 1024) return alert("파일 5MB 이하만 가능");
    thumbnailFile.value = file;
    const reader = new FileReader();
    reader.onloadend = () => {
      thumbnailUrl.value = reader.result as string;
    };
    reader.readAsDataURL(file);
  }
};

const removeThumbnail = () => {
  thumbnailUrl.value = "";
  thumbnailFile.value = null;
};

// --- Lifecycle ---------------------------------------
onMounted(() => {
  if (!isNew) {
    plan.value.title = "제주도 가족 여행 🏖️";
    plan.value.tags = ["제주도", "가족여행", "힐링"];
    plan.value.days = [
      {
        dayNumber: 1,
        date: getToday(),
        title: "Day 1",
        places: [],
        isCollapsed: false,
      },
    ];
  }
});
</script>

<template>
  <div class="relative w-full h-[calc(100vh-64px)] overflow-hidden bg-gray-100">
    <!-- Background Map (Full Screen) -->
    <div class="absolute inset-0 z-0">
      <KakaoMap
        :attractions="searchResults"
        :places="mapPlaces"
        :focus-day-index="currentFocusIndex"
        class="w-full h-full"
      />
    </div>

    <!-- Header Overlay (Top Gradient) -->
    <div
      class="absolute top-0 left-0 right-0 h-32 bg-gradient-to-b from-white/90 via-white/50 to-transparent z-10 pointer-events-none"
    ></div>

    <!-- Planner Editor Panel (Responsive) -->
    <!-- Desktop: Floating Left Panel / Mobile: Bottom Sheet -->
    <div
      class="z-20 flex flex-col bg-white/90 backdrop-blur-md shadow-2xl transition-all duration-300 ease-in-out border border-white/50 /* Mobile: Bottom Sheet */ fixed bottom-0 left-0 right-0 w-full rounded-t-3xl max-h-[85vh] /* Desktop: Floating Left Panel (Responsive Widths) */ md:absolute md:top-4 md:left-4 md:bottom-4 md:right-auto md:w-[360px] lg:w-[410px] 2xl:w-[480px] md:h-auto md:max-h-none md:rounded-2xl md:rounded-bl-2xl"
      :class="[
        /* Display visualization logic */
        isLeftPanelOpen
          ? isMobile
            ? 'h-[80vh]'
            : 'translate-x-0'
          : isMobile
          ? 'h-[140px]'
          : 'md:-translate-x-[380px] lg:-translate-x-[430px] 2xl:-translate-x-[500px]',
      ]"
    >
      <!-- Mobile Handle Bar (Drag Indicator) -->
      <div
        @click="isLeftPanelOpen = !isLeftPanelOpen"
        class="md:hidden w-full h-8 flex items-center justify-center cursor-pointer active:opacity-70"
      >
        <div class="w-12 h-1.5 bg-gray-300 rounded-full"></div>
      </div>

      <!-- Desktop Toggle Button (Attached to Panel) -->
      <button
        @click="isLeftPanelOpen = !isLeftPanelOpen"
        class="hidden md:flex absolute -right-8 top-1/2 -translate-y-1/2 w-8 h-24 bg-blue-600 shadow-xl rounded-r-2xl items-center justify-center text-white hover:w-10 hover:bg-blue-700 transition-all z-10"
        title="패널 토글"
      >
        <component :is="isLeftPanelOpen ? ChevronLeft : Menu" class="w-6 h-6" />
      </button>

      <!-- Panel Content -->
      <div class="flex-1 overflow-y-auto p-6 scrollbar-hide pt-2 md:pt-6">
        <!-- Cover Image & Title Area -->
        <div
          :class="{ 'hidden md:block': !isLeftPanelOpen }"
          class="mb-4 md:mb-8 transition-all"
        >
          <div
            class="relative h-32 md:h-48 rounded-xl overflow-hidden bg-gray-100 group mb-4 shadow-inner"
          >
            <img
              v-if="thumbnailUrl"
              :src="thumbnailUrl"
              class="w-full h-full object-cover"
            />
            <div
              v-else
              class="w-full h-full flex items-center justify-center text-gray-400"
            >
              <ImageIcon class="w-8 h-8 opacity-50" />
            </div>
            <!-- Upload Overlay -->
            <!-- Mobile: Always visible small button / Desktop: Hover -->
            <div
              class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2"
            >
              <label
                class="px-3 py-1.5 bg-white rounded-full text-xs font-bold cursor-pointer hover:bg-gray-100 flex items-center gap-1"
              >
                <Upload class="w-3 h-3" /> 변경
                <input
                  type="file"
                  class="hidden"
                  accept="image/*"
                  @change="handleImageUpload"
                />
              </label>
              <button
                v-if="thumbnailUrl"
                @click="removeThumbnail"
                class="px-3 py-1.5 bg-white text-red-500 rounded-full text-xs font-bold hover:bg-red-50"
              >
                삭제
              </button>
            </div>
          </div>

          <div class="flex items-center justify-center md:block">
            <input
              v-model="plan.title"
              placeholder="여행 제목"
              class="w-full text-2xl md:text-3xl font-black bg-transparent border-none p-0 focus:ring-0 placeholder-gray-400 mb-2 text-center md:text-left"
            />
          </div>

          <div
            class="flex flex-wrap items-center justify-center md:justify-start gap-2 mb-4"
          >
            <TagSelector
              mode="input"
              :selected-tags="plan.tags"
              @update:selectedTags="plan.tags = $event"
            />
          </div>

          <!-- Summary Stats -->
          <div
            class="flex gap-4 text-sm text-gray-600 bg-gray-50/80 p-3 rounded-lg border border-gray-100 justify-center md:justify-start"
          >
            <div class="flex items-center gap-1">
              <Calendar class="w-4 h-4 text-blue-500" />
              <span>{{ plan.days.length }}일</span>
            </div>
            <div class="w-px h-3 bg-gray-300"></div>
            <div class="flex items-center gap-1">
              <span class="font-bold text-green-600">₩</span>
              <span>{{ (plan.totalCost / 10000).toFixed(0) }}만원</span>
            </div>
          </div>
        </div>

        <!-- Day List (Draggable) -->
        <div class="space-y-6">
          <div
            v-for="(dayPlan, dayIndex) in plan.days"
            :key="dayIndex"
            class="bg-white rounded-xl border border-gray-100 shadow-sm p-4"
          >
            <!-- Date Headers -->
            <div
              class="flex items-center justify-between mb-4 pb-2 border-b border-gray-50"
            >
              <div class="flex items-center gap-3">
                <span
                  class="w-8 h-8 rounded-lg flex items-center justify-center font-bold text-sm cursor-pointer transition-colors"
                  :class="
                    currentFocusIndex === dayIndex
                      ? 'bg-blue-500 text-white shadow-md scale-110'
                      : 'bg-blue-100 text-blue-600 hover:bg-blue-200'
                  "
                  @click="toggleFocus(dayIndex)"
                  title="지도를 이 일정에만 집중하기"
                  >{{ dayPlan.dayNumber }}</span
                >
                <div>
                  <input
                    v-model="dayPlan.title"
                    class="font-bold text-lg bg-transparent border border-transparent rounded-md px-1 -ml-1 hover:bg-gray-100 hover:border-gray-200 focus:bg-white focus:border-blue-300 focus:ring-2 focus:ring-blue-100 focus:outline-none transition-all w-40 text-gray-800 placeholder-gray-300"
                    placeholder="일정 제목"
                  />
                  <div class="flex items-center gap-1">
                    <input
                      type="date"
                      v-model="dayPlan.date"
                      class="block text-xs font-medium text-gray-400 bg-transparent border border-transparent rounded px-1 -ml-1 hover:bg-gray-100 hover:text-gray-600 focus:bg-white focus:text-gray-800 focus:border-blue-300 focus:ring-1 focus:ring-blue-100 focus:outline-none transition-all cursor-pointer"
                      @click="(e: any) => e.target.showPicker && e.target.showPicker()"
                    />
                  </div>
                </div>
              </div>
              <button
                v-if="plan.days.length > 1"
                @click="deleteDay(dayIndex)"
                class="text-gray-400 hover:text-red-600 hover:bg-red-50 p-1 rounded-md transition-colors"
                title="일정 삭제"
              >
                <Trash2 class="w-4 h-4" />
              </button>
            </div>

            <!-- Places List -->
            <VueDraggable
              v-model="dayPlan.places"
              group="places"
              item-key="id"
              class="space-y-3"
              ghost-class="ghost"
              handle=".handle"
              @start="drag = true"
              @end="drag = false"
            >
              <template #item="{ element: place, index: placeIdx }">
                <PlaceBlock
                  :place="place"
                  :index="placeIdx"
                  @delete="() => deletePlace(dayIndex, place.id)"
                  @edit="openEditModal(place, dayIndex, placeIdx)"
                  class="mb-3 last:mb-0 cursor-pointer hover:shadow-md transition-all"
                  @click="openEditModal(place, dayIndex, placeIdx)"
                />
              </template>
            </VueDraggable>

            <div
              v-if="dayPlan.places.length === 0"
              class="text-center py-4 text-gray-400 text-xs border border-dashed border-gray-200 rounded-lg"
            >
              장소를 추가해보세요
            </div>
          </div>

          <button
            @click="addDay"
            class="w-full py-3 border-2 border-dashed border-gray-300 rounded-xl text-gray-400 font-bold hover:border-blue-400 hover:text-blue-500 hover:bg-blue-50 transition-all flex items-center justify-center gap-2"
          >
            <Plus class="w-5 h-5" /> 일정 추가
          </button>
        </div>
      </div>
    </div>

    <!-- Right Panel: Search & Results (Responsive Tooltip) -->
    <!-- Mobile: Top Center / Desktop: Top Right Floating -->
    <div
      class="absolute z-20 flex flex-col gap-2 pointer-events-none transition-all duration-300 ease-in-out w-[90%] left-1/2 -translate-x-1/2 top-4 md:w-auto md:left-auto md:translate-x-0 md:top-4 md:right-4 md:items-end"
    >
      <!-- Search Bar (Always Visible, pointer-events-auto) -->
      <div
        class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] 2xl:w-[520px] shadow-xl rounded-xl overflow-hidden transition-all duration-300"
      >
        <AttractionSearchForm
          @search="handleSearch"
          @reset="searchResults = []"
        />
      </div>

      <!-- Collapsed State: Show Results Button -->
      <div
        v-if="searchResults.length > 0 && !isRightPanelOpen"
        class="pointer-events-auto"
      >
        <button
          @click="isRightPanelOpen = true"
          class="flex items-center gap-2 px-4 py-2 bg-white/90 backdrop-blur-md text-blue-600 font-bold text-sm rounded-full shadow-lg hover:bg-blue-50 transition-all border border-blue-100"
        >
          <List class="w-4 h-4" />
          검색 결과 {{ searchResults.length }}건 보기
          <ChevronDown class="w-4 h-4" />
        </button>
      </div>

      <!-- Expanded State: Results List (Collapsible, pointer-events-auto) -->
      <transition name="slide-fade">
        <div
          v-if="searchResults.length > 0 && isRightPanelOpen"
          class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] 2xl:w-[520px] bg-white/90 backdrop-blur-md rounded-xl shadow-2xl border border-white/50 flex flex-col max-h-[60vh] md:max-h-[calc(100vh-280px)] transition-all duration-300"
        >
          <!-- Header (Larger) -->
          <div
            class="p-4 bg-white/50 border-b border-gray-100/50 flex justify-between items-center backdrop-blur-sm sticky top-0 z-10"
          >
            <div class="flex items-center gap-2">
              <span class="text-base font-bold text-gray-800"
                >검색 결과 {{ searchResults.length }}건</span
              >
            </div>
            <div class="flex items-center gap-2">
              <!-- Minimize Button -->
              <button
                @click="isRightPanelOpen = false"
                class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-600 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5"
              >
                <ChevronUp class="w-4 h-4" />
                접기
              </button>
              <!-- Clear Button -->
              <button
                @click="searchResults = []"
                class="px-4 py-2 bg-red-50 hover:bg-red-100 text-red-500 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5"
              >
                <Trash2 class="w-4 h-4" />
                초기화
              </button>
            </div>
          </div>

          <div class="flex-1 overflow-y-auto p-3 scrollbar-hide space-y-3">
            <div
              v-for="item in searchResults"
              :key="item.no"
              class="flex gap-4 p-3 bg-white rounded-xl border border-gray-100 hover:border-blue-300 hover:shadow-lg transition-all group cursor-pointer items-center"
            >
              <img
                :src="item.firstImage || '/placeholder.png'"
                class="w-20 h-20 rounded-lg bg-gray-200 object-cover shrink-0 shadow-sm"
              />
              <div
                class="flex-1 min-w-0 flex flex-col justify-center text-left gap-1"
              >
                <div class="font-bold text-base text-gray-800 truncate">
                  {{ item.title }}
                </div>
                <div class="text-sm text-gray-500 truncate">
                  {{ item.addr1 }}
                </div>
              </div>
              <!-- Add Button (Right Side) -->
              <button
                @click.stop="openAddModal(item)"
                class="ml-auto shrink-0 w-10 h-10 bg-blue-50 text-blue-600 rounded-full hover:bg-blue-500 hover:text-white transition-all flex items-center justify-center shadow-sm"
              >
                <Plus class="w-5 h-5" />
              </button>
            </div>
          </div>
        </div>
      </transition>
    </div>

    <!-- Scroll Navigation Controls (Remote) - Bottom Center (Absolute) -->
    <div
      class="hidden md:flex absolute bottom-6 left-1/2 -translate-x-1/2 z-50 items-center gap-1 bg-gray-900/90 backdrop-blur-md p-1.5 rounded-full shadow-2xl border border-white/20 hover:scale-105 transition-transform duration-200"
    >
      <!-- Scroll to Top -->
      <button
        @click="scrollToTop"
        class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"
        title="맨 위로"
      >
        <ArrowUp class="w-5 h-5" />
      </button>

      <!-- Divider -->
      <div class="w-px h-5 bg-white/20"></div>

      <!-- Scroll to Bottom -->
      <button
        @click="scrollToBottom"
        class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"
        title="맨 아래로"
      >
        <ArrowDown class="w-5 h-5" />
      </button>
    </div>

    <!-- Place Detail Modal -->
    <PlaceDetailModal
      v-if="isDetailModalOpen && targetPlaceForModal"
      :place="targetPlaceForModal"
      :days="plan.days"
      :initial-day-index="targetDayIndex"
      :is-edit-mode="isEditingMode"
      @close="isDetailModalOpen = false"
      @save="handleModalSave"
    />
  </div>
</template>

<style scoped>
/* 커스텀 스크롤바 숨김 처리 */
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* 트랜지션 효과 */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
}
.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(-10px);
  opacity: 0;
}
</style>
