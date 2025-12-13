<script setup lang="ts">
// --- Imports ------------------------------------------
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Plus,
  Save,
  Users,
  Calendar,
  Image as ImageIcon,
  Upload,
  CheckCircle2,
  Trash2,
} from "lucide-vue-next";
import KakaoMap from "../../components/map/KakaoMap.vue";
import AttractionSearchForm from "../../components/map/AttractionSearchForm.vue";
import PlaceBlock from "../../components/PlaceBlock.vue";
import TagSelector from "../../components/TagSelector.vue";
import Modal from "../../components/Modal.vue";
import type { Place, DayPlan, TravelPlan } from "../../types/planner";
import { listAttractions } from "../../api/attraction";

// --- Route Setup --------------------------------------
const route = useRoute();
const router = useRouter();

const planId = route.params.id as string;
const isNew = planId === "new";

// --- Helper Functions ---------------------------------
// 오늘 날짜 구하는 헬퍼 함수 (YYYY-MM-DD)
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
// 여행 계획 전체 데이터
const plan = ref<TravelPlan>({
  title: "",
  description: "",
  totalCost: 0,
  tags: [],
  days: [
    // 기본적으로 1일차는 생성된 상태로 시작 (오늘 날짜 기준)
    {
      dayNumber: 1,
      date: getToday(),
      title: "Day 1",
      places: [],
      isCollapsed: false,
    },
  ],
});

const searchResults = ref<any[]>([]);
const thumbnailUrl = ref("");
const thumbnailFile = ref<File | null>(null);

// 지도로 보낼 데이터 가공 (2차원 배열 -> 1차원 배열)
const mapPlaces = computed(() => {
  return plan.value.days.flatMap((day) =>
    day.places.map((place) => ({
      ...place,
      dayNumber: day.dayNumber, // 마커 색상 결정용
      dayTitle: day.title,
    }))
  );
});

// --- Methods ----------------------------------------
// [Search Logic]
const handleSearch = async (params: any) => {
  console.log("Search params:", params);
  try {
    const { data } = await listAttractions(params);
    console.log("검색 결과:", data);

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
    }
  } catch (error) {
    console.error("관광지 검색 실패:", error);
    alert("관광지 데이터를 불러오는데 실패했습니다.");
  }
};

// [Plan Logic]
// 배열 순서에 맞춰 Day 번호와 타이틀 재정렬
const recalculateDates = () => {
  plan.value.days.forEach((day, index) => {
    day.dayNumber = index + 1;
    // 제목이 "Day X" 형식일 때만 번호 업데이트 (사용자가 "제주도 2일차" 처럼 바꿨으면 유지)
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
  if (
    targetDay &&
    confirm(
      `${targetDay.title} 일정을 삭제하시겠습니까? 포함된 장소들이 모두 삭제됩니다.`
    )
  ) {
    plan.value.days.splice(index, 1);
    recalculateDates();
  }
};

// [Place Logic]
// 유니크 ID 생성 헬퍼
const generateUniqueId = () => {
  return Date.now().toString() + Math.random().toString(36).substr(2, 9);
};

// 검색 결과를 내 일정 포맷으로 변환하여 추가하는 함수
const addPlaceToDay = (searchResult: any, targetDayIndex: number = -1) => {
  // Day 지정이 없으면(-1), 마지막 날짜에 추가
  const realTargetIndex =
    targetDayIndex === -1 ? plan.value.days.length - 1 : targetDayIndex;

  const newPlace: Place = {
    id: generateUniqueId(),
    kakaoId: searchResult.id || searchResult.no, // API 응답 필드 호환
    name: searchResult.place_name || searchResult.title,
    contentTypeId:
      parseInt(searchResult.content_type_id) ||
      searchResult.contentTypeId ||
      12,
    address: searchResult.address_name || searchResult.addr1,
    latitude: parseFloat(searchResult.y || searchResult.latitude),
    longitude: parseFloat(searchResult.x || searchResult.longitude),
    imageUrl: searchResult.first_image || searchResult.firstImage,
    tags: [],
    // Place 인터페이스에 cost, memo 등이 있다면 초기화 필요할 수 있음
    cost: 0,
    memo: "",
  };

  // Vue의 반응성 시스템에 의해 배열에 push 되는 순간 화면이 갱신됨
  if (plan.value.days[realTargetIndex]) {
    plan.value.days[realTargetIndex].places.push(newPlace);
  }
};

// KakaoMap 컴포넌트에서 호출할 수 있도록 래퍼 함수 (마지막 날짜에 추가)
// @ts-ignore (템플릿에서 사용)
// KakaoMap 컴포넌트에서 호출할 수 있도록 래퍼 함수 (마지막 날짜에 추가)
// @ts-ignore (템플릿에서 사용)
const onLocationSelectFromMap = (loc: any) => addPlaceToDay(loc, -1);

const updatePlace = (
  dayIndex: number,
  placeId: string,
  updates: Partial<Place>
) => {
  const dayPlan = plan.value.days[dayIndex];
  if (!dayPlan) return;

  const placeIndex = dayPlan.places.findIndex((p) => p.id === placeId);

  if (placeIndex !== -1) {
    const { id: _, ...safeUpdates } = updates; // id는 수정 불가하도록 제외
    dayPlan.places[placeIndex] = {
      ...dayPlan.places[placeIndex],
      ...safeUpdates,
    } as Place;
  }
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
    if (!file.type.startsWith("image/")) {
      alert("이미지 파일만 업로드 가능합니다.");
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      alert("파일 크기는 5MB 이하여야 합니다.");
      return;
    }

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
    // [기존 데이터 로드 시뮬레이션]
    plan.value.title = "제주도 가족 여행 🏖️";
    plan.value.tags = ["제주도", "가족여행", "힐링"];

    plan.value.days = [
      {
        dayNumber: 1,
        date: getToday(), // 실제로는 서버에서 받은 날짜 사용
        title: "Day 1",
        places: [], // 실제 장소 데이터가 있다면 여기에 포함
        isCollapsed: false,
      },
      // 필요하다면 Day 2, Day 3 추가...
    ];
  }
});
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Hero Banner (Notion Style) -->
    <div
      class="group relative w-full h-64 md:h-80 bg-gray-100 rounded-3xl overflow-hidden mb-8 shadow-md transition-all hover:shadow-lg"
    >
      <div v-if="thumbnailUrl" class="w-full h-full">
        <img :src="thumbnailUrl" class="w-full h-full object-cover" />
        <div
          class="absolute inset-0 bg-gradient-to-t from-black/40 via-transparent to-transparent opacity-60"
        ></div>
      </div>
      <div
        v-else
        class="w-full h-full bg-gradient-to-br from-slate-50 to-gray-100 flex items-center justify-center"
      >
        <div class="text-center text-gray-400">
          <ImageIcon class="w-12 h-12 mx-auto mb-2 opacity-30" />
          <span class="text-sm font-medium">커버 이미지를 추가해보세요</span>
        </div>
      </div>

      <!-- Cover Actions (Hover) -->
      <div
        class="absolute bottom-6 right-6 flex gap-2 opacity-0 group-hover:opacity-100 transition-all transform translate-y-2 group-hover:translate-y-0"
      >
        <label
          class="px-4 py-2 bg-white/80 backdrop-blur-md rounded-full text-xs font-bold text-gray-800 cursor-pointer hover:bg-white shadow-sm flex items-center gap-2 transition-colors"
        >
          <Upload class="w-3.5 h-3.5" />
          커버 변경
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
          class="px-4 py-2 bg-white/80 backdrop-blur-md rounded-full text-xs font-bold text-red-500 hover:bg-red-50 shadow-sm transition-colors"
        >
          삭제
        </button>
      </div>
    </div>

    <!-- Title & Meta Section (Unified) -->
    <div class="mb-10 px-2">
      <div class="flex flex-col gap-4">
        <!-- Row 1: Title & Actions -->
        <div
          class="flex flex-col md:flex-row md:items-start justify-between gap-4"
        >
          <input
            placeholder="여행 제목을 입력해주세요"
            v-model="plan.title"
            class="flex-1 w-full text-5xl md:text-6xl font-black border-0 bg-transparent focus:outline-none focus:ring-0 px-0 placeholder:text-gray-200 tracking-tight text-gray-900 leading-tight"
          />

          <div class="flex gap-3 shrink-0 pt-2">
            <!-- Buttons removed for cleanup -->
          </div>
        </div>

        <!-- Row 2: Split Meta Layout (Grid Aligned with Main Content 7:5) -->
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 mt-2 items-start">
          <!-- Left: Stats & Tag Display (Aligns with Map - 7 cols) -->
          <div class="lg:col-span-7 flex flex-col items-start gap-3 min-w-0">
            <!-- Stats Group -->
            <div
              class="flex items-center gap-4 font-medium text-sm bg-gray-50 px-3 py-1.5 rounded-lg border border-gray-100"
            >
              <div class="flex items-center gap-1.5 text-gray-600">
                <Calendar class="w-4 h-4 text-blue-500" />
                <span
                  >{{
                    plan.days.reduce((sum, d) => sum + d.places.length, 0)
                  }}개 장소</span
                >
              </div>
              <div class="w-px h-3 bg-gray-300"></div>
              <div class="flex items-center gap-1.5 text-gray-600">
                <span class="font-bold text-green-600">₩</span>
                <span>{{ (plan.totalCost / 10000).toFixed(0) }}만원</span>
              </div>
              <div class="w-px h-3 bg-gray-300"></div>
              <div class="flex items-center gap-1.5 text-gray-600">
                <Users class="w-4 h-4 text-purple-500" />
                <span>1명</span>
              </div>
            </div>

            <!-- Tag Display (Stacks Below Stats) -->
            <div class="w-full">
              <TagSelector
                mode="display"
                :selected-tags="plan.tags"
                @update:selectedTags="plan.tags = $event"
              />
            </div>
          </div>

          <!-- Right: Tag Input (Aligns with Place List - 5 cols) -->
          <div class="lg:col-span-5 w-full">
            <TagSelector
              mode="input"
              :selected-tags="plan.tags"
              @update:selectedTags="plan.tags = $event"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- Main Content (Floating Cards) -->
    <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Left Column: Map & Search (Sticky) -->
      <div class="lg:col-span-7 lg:sticky lg:top-8 space-y-4">
        <div
          class="relative h-[calc(100vh-180px)] rounded-3xl overflow-hidden shadow-2xl shadow-gray-200/50 bg-white ring-1 ring-gray-100"
        >
          <AttractionSearchForm
            @search="handleSearch"
            class="absolute top-6 left-6 z-10 max-w-xl w-full shadow-lg"
          />
          <KakaoMap :attractions="searchResults" :places="mapPlaces" />

          <!-- Search Results Overlay -->
          <div
            v-if="searchResults.length > 0"
            class="absolute bottom-6 left-6 right-6 bg-white/90 backdrop-blur-xl p-4 rounded-2xl shadow-2xl max-h-64 overflow-y-auto z-10 ring-1 ring-black/5"
          >
            <div
              class="flex items-center justify-between mb-3 sticky top-0 bg-white/0 pb-2 border-b border-gray-100/50"
            >
              <h4 class="text-sm font-bold text-gray-800">
                검색 결과 ({{ searchResults.length }}개)
              </h4>
              <button
                class="text-xs text-gray-500 hover:text-gray-800 bg-gray-100 px-2 py-1 rounded-md"
              >
                닫기
              </button>
            </div>
            <div class="space-y-2">
              <div
                v-for="item in searchResults"
                :key="item.no"
                class="group flex items-center justify-between p-3 bg-white/50 hover:bg-white rounded-xl border border-transparent hover:border-blue-200 hover:shadow-sm transition-all cursor-pointer"
              >
                <div class="flex items-center gap-3 overflow-hidden">
                  <div
                    class="w-12 h-12 rounded-lg bg-gray-100 shrink-0 overflow-hidden"
                  >
                    <img
                      v-if="item.firstImage"
                      :src="item.firstImage"
                      class="w-full h-full object-cover"
                    />
                    <div
                      v-else
                      class="w-full h-full flex items-center justify-center text-gray-300"
                    >
                      <ImageIcon class="w-5 h-5" />
                    </div>
                  </div>
                  <div class="truncate">
                    <div
                      class="font-bold text-sm text-gray-800 group-hover:text-blue-600 transition-colors"
                    >
                      {{ item.title }}
                    </div>
                    <div class="text-xs text-gray-500 truncate">
                      {{ item.addr1 }}
                    </div>
                  </div>
                </div>
                <button
                  @click="addPlaceToDay(item)"
                  class="shrink-0 ml-2 w-8 h-8 flex items-center justify-center bg-blue-50 text-blue-600 rounded-full hover:bg-blue-500 hover:text-white transition-all"
                  title="일정에 추가"
                >
                  <Plus class="w-5 h-5" />
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Column: Planner Editor -->
      <div
        class="lg:col-span-5 space-y-6 lg:h-[calc(100vh-180px)] lg:overflow-y-auto pr-2 [&::-webkit-scrollbar]:hidden [-ms-overflow-style:none] [scrollbar-width:none]"
      >
        <!-- Day Schedule List -->
        <div
          v-for="(dayPlan, dayIndex) in plan.days"
          :key="dayIndex"
          class="bg-white rounded-3xl shadow-xl shadow-gray-200/50 p-6 ring-1 ring-gray-100"
        >
          <div class="flex items-center justify-between mb-6">
            <div class="flex items-center gap-3 flex-1">
              <div class="flex items-center gap-2">
                <span
                  class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0"
                >
                  <Calendar class="w-4 h-4" />
                </span>
                <!-- [Changed] Day 제목 입력 필드 -->
                <input
                  v-model="dayPlan.title"
                  class="font-bold text-gray-900 text-xl border-2 border-transparent hover:border-gray-200 hover:bg-gray-50 focus:bg-white focus:border-blue-500 rounded-lg px-2 -ml-2 py-1 transition-all duration-200 focus:outline-none w-full min-w-[100px] placeholder-gray-300"
                  placeholder="Day 입력"
                  @keyup.enter="($event.target as HTMLInputElement).blur()"
                />
              </div>
              <!-- [Changed] 날짜 선택기 (input type="date") -->
              <div class="relative group">
                <input
                  type="date"
                  v-model="dayPlan.date"
                  class="text-xs font-bold px-3 py-1.5 bg-gray-100 group-hover:bg-blue-50 group-hover:text-blue-600 rounded-full text-gray-600 shrink-0 border-none focus:ring-2 focus:ring-blue-200 focus:outline-none cursor-pointer transition-all duration-200"
                  @click="($event.target as HTMLInputElement).showPicker()"
                />
              </div>
            </div>

            <button
              v-if="plan.days.length > 1"
              @click="deleteDay(dayIndex)"
              class="text-gray-400 hover:text-red-500 hover:bg-red-50 p-2 rounded-full transition-colors shrink-0 ml-2"
              title="Day 삭제"
            >
              <Trash2 class="w-4 h-4" />
            </button>
          </div>

          <div class="space-y-4 min-h-[100px]">
            <PlaceBlock
              v-for="(place, index) in dayPlan.places"
              :key="place.id"
              :place="place"
              :index="index"
              @update="(updates) => updatePlace(dayIndex, place.id, updates)"
              @delete="() => deletePlace(dayIndex, place.id)"
            />

            <!-- Empty State for Day -->
            <div
              v-if="dayPlan.places.length === 0"
              class="flex flex-col items-center justify-center h-32 border-2 border-dashed border-gray-100 rounded-2xl bg-gray-50/50 text-gray-400"
            >
              <p class="text-xs font-medium text-gray-500">
                일정이 비어있습니다
              </p>
              <p class="text-[10px] mt-1 text-gray-400">장소를 추가해보세요</p>
            </div>
          </div>
        </div>

        <!-- Add Day Button -->
        <button
          @click="addDay"
          class="w-full py-3 border-2 border-dashed border-gray-200 rounded-2xl flex items-center justify-center text-gray-400 hover:border-blue-400 hover:bg-blue-50 hover:text-blue-600 transition-all font-bold"
        >
          <Plus class="w-5 h-5 mr-2" />
          일정 추가하기
        </button>
      </div>
    </div>

    <!-- Dialogs removed for cleanup -->
  </div>
</template>
