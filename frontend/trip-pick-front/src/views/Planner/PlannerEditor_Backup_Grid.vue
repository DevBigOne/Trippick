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
import draggable from "vuedraggable";
import type { Place, DayPlan, TravelPlan } from "../../types/planner";
import { listAttractions } from "../../api/attraction";

// --- Route Setup --------------------------------------
const route = useRoute();
const router = useRouter();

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

const searchResults = ref<any[]>([]);
const thumbnailUrl = ref("");
const thumbnailFile = ref<File | null>(null);

const mapPlaces = computed(() => {
  return plan.value.days.flatMap((day) =>
    day.places.map((place) => ({
      ...place,
      dayNumber: day.dayNumber,
      dayTitle: day.title,
    }))
  );
});

// --- Methods ----------------------------------------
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
    }
  } catch (error) {
    console.error("관광지 검색 실패:", error);
    alert("검색 실패");
  }
};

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

const generateUniqueId = () =>
  Date.now().toString() + Math.random().toString(36).substr(2, 9);

const addPlaceToDay = (searchResult: any, targetDayIndex: number = -1) => {
  const realTargetIndex =
    targetDayIndex === -1 ? plan.value.days.length - 1 : targetDayIndex;

  const newPlace: Place = {
    id: generateUniqueId(),
    kakaoId: searchResult.id || searchResult.no,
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
    cost: 0,
    memo: "",
  };

  if (plan.value.days[realTargetIndex]) {
    plan.value.days[realTargetIndex].places.push(newPlace);
  }
};

const updatePlace = (
  dayIndex: number,
  placeId: string,
  updates: Partial<Place>
) => {
  const dayPlan = plan.value.days[dayIndex];
  if (!dayPlan) return;
  const placeIndex = dayPlan.places.findIndex((p) => p.id === placeId);
  if (placeIndex !== -1) {
    const { id: _, ...safeUpdates } = updates;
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
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Hero Banner -->
    <div
      class="group relative w-full h-64 md:h-80 bg-gray-100 rounded-3xl overflow-hidden mb-8 shadow-md"
    >
      <div v-if="thumbnailUrl" class="w-full h-full">
        <img :src="thumbnailUrl" class="w-full h-full object-cover" />
        <div class="absolute inset-0 bg-black/40"></div>
      </div>
      <div
        v-else
        class="w-full h-full flex items-center justify-center bg-gray-50 text-gray-400"
      >
        <ImageIcon class="w-12 h-12" />
      </div>
      <!-- Cover Actions -->
      <div
        class="absolute bottom-6 right-6 flex gap-2 opacity-0 group-hover:opacity-100 transition-all"
      >
        <label
          class="px-4 py-2 bg-white/80 rounded-full text-xs font-bold cursor-pointer hover:bg-white"
        >
          <Upload class="w-3.5 h-3.5 inline mr-1" /> 커버 변경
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
          class="px-4 py-2 bg-white/80 rounded-full text-xs font-bold text-red-500 hover:bg-white"
        >
          삭제
        </button>
      </div>
    </div>

    <!-- Title Section -->
    <div class="mb-10 px-2">
      <input
        v-model="plan.title"
        placeholder="여행 제목 입력"
        class="w-full text-5xl font-black bg-transparent border-none focus:ring-0 placeholder-gray-300"
      />
      <div class="flex items-center gap-4 mt-4 text-sm text-gray-600">
        <span>{{ plan.days.length }}일간의 여행</span>
        <span class="w-px h-3 bg-gray-300"></span>
        <span>예상 지출 {{ (plan.totalCost / 10000).toFixed(0) }}만원</span>
      </div>
      <div class="mt-4">
        <TagSelector
          mode="input"
          :selected-tags="plan.tags"
          @update:selectedTags="plan.tags = $event"
        />
      </div>
    </div>

    <!-- Main Content: Grid Layout -->
    <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Left: Map & Search -->
      <div class="lg:col-span-7 space-y-4">
        <div
          class="h-[600px] rounded-3xl overflow-hidden shadow-lg border border-gray-100 relative"
        >
          <AttractionSearchForm
            @search="handleSearch"
            class="absolute top-4 left-4 z-10 w-full max-w-md"
          />
          <KakaoMap :attractions="searchResults" :places="mapPlaces" />

          <!-- Search Results List Overlay -->
          <div
            v-if="searchResults.length > 0"
            class="absolute bottom-4 left-4 right-4 max-h-48 overflow-y-auto bg-white/90 backdrop-blur rounded-xl p-3 shadow-xl z-10"
          >
            <div
              v-for="item in searchResults"
              :key="item.no"
              class="flex justify-between items-center p-2 hover:bg-blue-50 rounded-lg cursor-pointer group"
            >
              <span class="truncate font-medium text-sm">{{ item.title }}</span>
              <button
                @click="addPlaceToDay(item)"
                class="text-xs bg-blue-100 text-blue-600 px-2 py-1 rounded-full opacity-0 group-hover:opacity-100 transition-opacity"
              >
                추가
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Right: Planner List -->
      <div class="lg:col-span-5 space-y-6">
        <div
          v-for="(dayPlan, dayIndex) in plan.days"
          :key="dayIndex"
          class="bg-white rounded-3xl border border-gray-100 shadow-sm p-6"
        >
          <div class="flex justify-between items-center mb-4">
            <div class="flex gap-2 items-center">
              <span
                class="bg-blue-100 text-blue-600 w-8 h-8 rounded-full flex items-center justify-center font-bold text-sm"
                >{{ dayPlan.dayNumber }}</span
              >
              <input
                v-model="dayPlan.title"
                class="font-bold text-lg bg-transparent border-none p-0 focus:ring-0"
              />
            </div>
            <button
              v-if="plan.days.length > 1"
              @click="deleteDay(dayIndex)"
              class="text-gray-300 hover:text-red-500"
            >
              <Trash2 class="w-4 h-4" />
            </button>
          </div>

          <div class="space-y-3">
            <draggable
              v-model="dayPlan.places"
              group="places"
              item-key="id"
              ghost-class="opacity-50"
              handle=".drag-handle"
            >
              <template #item="{ element: place, index }">
                <PlaceBlock
                  :place="place"
                  :index="index"
                  @update="
                    (updates) => updatePlace(dayIndex, place.id, updates)
                  "
                  @delete="() => deletePlace(dayIndex, place.id)"
                />
              </template>
            </draggable>
            <div
              v-if="dayPlan.places.length === 0"
              class="text-center py-8 text-gray-400 text-xs border-2 border-dashed border-gray-100 rounded-xl"
            >
              장소를 추가하세요
            </div>
          </div>
        </div>
        <button
          @click="addDay"
          class="w-full py-4 border-2 border-dashed border-gray-200 rounded-2xl text-gray-400 hover:border-blue-400 hover:text-blue-500 font-bold flex items-center justify-center gap-2"
        >
          <Plus class="w-5 h-5" /> Day 추가
        </button>
      </div>
    </div>
  </div>
</template>
