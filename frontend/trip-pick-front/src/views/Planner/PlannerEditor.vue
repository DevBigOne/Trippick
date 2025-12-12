<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Plus,
  Save,
  Share2,
  Users,
  Calendar,
  Image as ImageIcon,
  Upload,
  X,
  CheckCircle2,
  ArrowLeft,
} from "lucide-vue-next";
import KakaoMap from "../../components/map/KakaoMap.vue";
import AttractionSearchForm from "../../components/map/AttractionSearchForm.vue";
import PlaceBlock from "../../components/PlaceBlock.vue";
import TagSelector from "../../components/TagSelector.vue";
import Modal from "../../components/Modal.vue";
import type { Place } from "../../types/planner";
import { listAttractions } from "../../api/attraction";

const searchResults = ref<any[]>([]);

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

const route = useRoute();
const router = useRouter();

const planId = route.params.id as string;
const isNew = planId === "new";

const planTitle = ref("");
const thumbnailUrl = ref("");
const thumbnailFile = ref<File | null>(null);
const places = ref<Place[]>([]);
const tags = ref<string[]>([]);
const showSaveDialog = ref(false);
const isSaving = ref(false);
const showInviteDialog = ref(false);
const inviteEmail = ref("");

const handleInvite = () => {
  if (!inviteEmail.value) {
    alert("이메일을 입력해주세요.");
    return;
  }
  // 초대 로직 시뮬레이션
  alert(`${inviteEmail.value}님에게 초대장을 보냈습니다!`);
  inviteEmail.value = "";
  showInviteDialog.value = false;
};

const totalBudget = computed(() =>
  places.value.reduce((sum, place) => sum + (place.budget || 0), 0)
);

const mapLocations = computed(() =>
  places.value
    .filter((place) => place.coordinates)
    .map((place) => ({
      lat: place.coordinates!.lat,
      lng: place.coordinates!.lng,
      name: place.name,
      address: place.location,
    }))
);

const addPlace = () => {
  const newPlace: Place = {
    id: Date.now().toString(),
    name: "",
    type: "attraction",
    location: "",
    budget: 0,
    notes: "",
    tags: [],
  };
  places.value.push(newPlace);
};

const updatePlace = (id: string, updates: Partial<Place>) => {
  const index = places.value.findIndex((p) => p.id === id);
  if (index !== -1) {
    const { id: _, ...safeUpdates } = updates;
    places.value[index] = Object.assign(
      {},
      places.value[index],
      safeUpdates
    ) as Place;
  }
};

const deletePlace = (id: string) => {
  places.value = places.value.filter((p) => p.id !== id);
};

const handleLocationSelect = (location: {
  lat: number;
  lng: number;
  name: string;
  address: string;
}) => {
  const newPlace: Place = {
    id: Date.now().toString(),
    name: location.name,
    type: "attraction",
    location: location.address,
    budget: 0,
    notes: "",
    tags: [],
    coordinates: { lat: location.lat, lng: location.lng },
  };
  places.value.push(newPlace);
};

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

const handleSave = () => {
  isSaving.value = true;
  // 저장 로직 시뮬레이션
  setTimeout(() => {
    isSaving.value = false;
    showSaveDialog.value = false;
    router.push("/planner");
  }, 1000);
};

onMounted(() => {
  if (!isNew) {
    // 기존 데이터 로드 시뮬레이션
    planTitle.value = "제주도 가족 여행 🏖️";
    tags.value = ["제주도", "가족여행", "힐링"];
    // places 로드...
  }
});
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- 1. Hero Banner (Notion Style) -->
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

    <!-- 2. Title & Meta Section (Unified) -->
    <div class="mb-10 px-2">
      <div class="flex flex-col gap-4">
        <!-- Row 1: Title & Actions -->
        <div
          class="flex flex-col md:flex-row md:items-start justify-between gap-4"
        >
          <input
            placeholder="여행 제목을 입력해주세요"
            v-model="planTitle"
            class="flex-1 w-full text-5xl md:text-6xl font-black border-0 bg-transparent focus:outline-none focus:ring-0 px-0 placeholder:text-gray-200 tracking-tight text-gray-900 leading-tight"
          />

          <!-- Action Buttons -->
          <div class="flex gap-3 shrink-0 pt-2">
            <button
              @click="showInviteDialog = true"
              class="inline-flex items-center justify-center rounded-xl text-sm font-bold bg-white border border-gray-200 hover:bg-gray-50 text-gray-700 h-11 px-5 gap-2 transition-colors"
            >
              <Users class="w-4 h-4" />
              초대
            </button>
            <button
              @click="showSaveDialog = true"
              class="inline-flex items-center justify-center rounded-xl text-sm font-bold bg-black text-white hover:bg-gray-800 shadow-md hover:shadow-lg h-11 px-6 gap-2 transition-all transform hover:-translate-y-0.5"
            >
              <Save class="w-4 h-4" />
              저장
            </button>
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
                <span>{{ places.length }}개 장소</span>
              </div>
              <div class="w-px h-3 bg-gray-300"></div>
              <div class="flex items-center gap-1.5 text-gray-600">
                <span class="font-bold text-green-600">₩</span>
                <span>{{ (totalBudget / 10000).toFixed(0) }}만원</span>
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
                :selected-tags="tags"
                @update:selectedTags="tags = $event"
              />
            </div>
          </div>

          <!-- Right: Tag Input (Aligns with Place List - 5 cols) -->
          <div class="lg:col-span-5 w-full">
            <TagSelector
              mode="input"
              :selected-tags="tags"
              @update:selectedTags="tags = $event"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 3. Main Content (Floating Cards) -->
    <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Left Column: Map & Search (Sticky) -->
      <div class="lg:col-span-7 lg:sticky lg:top-8 space-y-4">
        <div
          class="relative h-[calc(100vh-180px)] rounded-3xl overflow-hidden shadow-2xl shadow-gray-200/50 bg-white ring-1 ring-gray-100"
        >
          <AttractionSearchForm
            @search="handleSearch"
            class="absolute top-6 left-6 z-10 max-w-md w-full shadow-lg"
          />
          <KakaoMap :attractions="searchResults" />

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
      <div class="lg:col-span-5 space-y-6">
        <!-- Places List -->
        <div
          class="bg-white rounded-3xl shadow-xl shadow-gray-200/50 p-6 ring-1 ring-gray-100"
        >
          <div class="flex items-center justify-between mb-6">
            <h3 class="font-bold text-gray-900 flex items-center gap-2 text-xl">
              <span
                class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600"
              >
                <Calendar class="w-4 h-4" />
              </span>
              Day 1
            </h3>
            <span
              class="text-xs font-bold px-3 py-1.5 bg-gray-100 rounded-full text-gray-600"
              >2024.05.01</span
            >
          </div>

          <div class="space-y-4 min-h-[300px]">
            <PlaceBlock
              v-for="(place, index) in places"
              :key="place.id"
              :place="place"
              :index="index"
              @update="(updates) => updatePlace(place.id, updates)"
              @delete="() => deletePlace(place.id)"
            />

            <!-- Empty State -->
            <div
              v-if="places.length === 0"
              class="flex flex-col items-center justify-center h-48 border-2 border-dashed border-gray-100 rounded-2xl bg-gray-50/50 text-gray-400"
            >
              <div
                class="w-12 h-12 bg-white rounded-full shadow-sm flex items-center justify-center mb-3"
              >
                <ArrowLeft class="w-5 h-5 text-blue-400" />
              </div>
              <p class="text-sm font-medium text-gray-500">
                지도에서 장소를 선택해주세요
              </p>
              <p class="text-xs mt-1 text-gray-400">
                검색 결과의 [+] 버튼을 누르면 추가됩니다
              </p>
            </div>
          </div>

          <!-- Manual Add Button -->
          <button
            @click="addPlace"
            class="w-full mt-6 py-4 border border-dashed border-gray-200 rounded-2xl flex items-center justify-center text-gray-400 hover:border-blue-400 hover:bg-blue-50 hover:text-blue-600 transition-all text-sm font-bold"
          >
            <Plus class="w-4 h-4 mr-2" />
            직접 입력하여 추가하기
          </button>
        </div>
      </div>
    </div>

    <!-- Save Dialog -->
    <Modal
      :is-open="showSaveDialog"
      title="여행 계획 저장"
      description="현재 여행 계획을 저장하시겠습니까?"
      @close="showSaveDialog = false"
    >
      <div class="flex justify-end gap-3 mt-6">
        <button
          @click="showSaveDialog = false"
          class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium hover:bg-gray-50"
        >
          취소
        </button>
        <button
          @click="handleSave"
          class="px-4 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md text-sm font-medium hover:from-blue-600 hover:to-purple-700 flex items-center gap-2"
        >
          <component :is="isSaving ? CheckCircle2 : Save" class="w-4 h-4" />
          저장
        </button>
      </div>
    </Modal>

    <!-- Invite Dialog -->
    <Modal
      :is-open="showInviteDialog"
      title="협업자 초대"
      description="함께 여행 계획을 편집할 친구의 이메일을 입력하세요."
      @close="showInviteDialog = false"
    >
      <div class="mt-4">
        <label class="block text-sm font-medium text-gray-700 mb-1"
          >이메일 주소</label
        >
        <input
          v-model="inviteEmail"
          type="email"
          placeholder="friend@example.com"
          class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
          @keyup.enter="handleInvite"
        />
      </div>
      <div class="flex justify-end gap-3 mt-6">
        <button
          @click="showInviteDialog = false"
          class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium hover:bg-gray-50"
        >
          취소
        </button>
        <button
          @click="handleInvite"
          class="px-4 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md text-sm font-medium hover:from-blue-600 hover:to-purple-700 flex items-center gap-2"
        >
          <Users class="w-4 h-4" />
          초대 보내기
        </button>
      </div>
    </Modal>
  </div>
</template>
