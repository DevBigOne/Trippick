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

const handleSearch = (params: any) => {
  console.log("Search params:", params);

  // API 호출
  listAttractions(
    params,
    ({ data }) => {
      console.log("검색결과: ", data);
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
    },
    (error) => {
      console.error("관광지 검색 실패: ", error);
      alert("관광지 데이터를 불러오는데 실패했습니다.");
    }
  );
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
    <!-- 뒤로가기 버튼 -->
    <button
      @click="router.push('/planner')"
      class="mb-4 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-gray-900 hover:bg-gray-100 px-3 py-2 rounded-md transition-colors"
    >
      <ArrowLeft class="w-4 h-4" />
      내 여행 계획 목록
    </button>

    <!-- Header -->
    <div class="mb-8">
      <div
        class="bg-white rounded-lg shadow-xl border-0 overflow-hidden mb-6 relative"
      >
        <div
          class="absolute top-0 right-0 w-64 h-64 bg-gradient-to-br from-purple-200/20 to-blue-200/20 rounded-full blur-3xl -z-10"
        ></div>
        <div
          class="absolute bottom-0 left-0 w-48 h-48 bg-gradient-to-tr from-blue-200/20 to-purple-200/20 rounded-full blur-3xl -z-10"
        ></div>

        <div class="p-8">
          <!-- 제목 입력 -->
          <div class="mb-6">
            <label class="text-sm text-gray-500 mb-2 flex items-center gap-2">
              <span
                class="w-1.5 h-1.5 rounded-full bg-gradient-to-r from-blue-500 to-purple-600"
              ></span>
              여행 계획 제목
            </label>
            <input
              placeholder="예: 제주도 힐링 3박4일 ✨"
              v-model="planTitle"
              class="w-full text-3xl font-bold border-0 bg-transparent focus:outline-none focus:ring-0 px-0 placeholder:text-gray-300"
            />
            <div
              class="h-1 bg-gradient-to-r from-blue-500 via-purple-500 to-pink-500 rounded-full mt-2 opacity-50"
            ></div>
          </div>

          <!-- 액션 버튼들 -->
          <div class="flex flex-wrap gap-3">
            <button
              @click="showInviteDialog = true"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:text-accent-foreground h-10 px-4 py-2 gap-2 border-2 hover:border-purple-300 hover:bg-purple-50"
            >
              <Users class="w-4 h-4" />
              협업자 초대
            </button>
            <button
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:text-accent-foreground h-10 px-4 py-2 gap-2 border-2 hover:border-blue-300 hover:bg-blue-50"
            >
              <Share2 class="w-4 h-4" />
              공유
            </button>
            <button
              @click="showSaveDialog = true"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white hover:from-blue-600 hover:to-purple-700 shadow-lg hover:shadow-xl h-10 px-4 py-2 gap-2"
            >
              <Save class="w-4 h-4" />
              저장
            </button>
          </div>
        </div>
      </div>

      <!-- Stats -->
      <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div
          class="bg-white rounded-lg shadow-md hover:shadow-lg transition-all p-6"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center"
            >
              <Calendar class="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <p class="text-gray-600 text-sm">장소 수</p>
              <p class="text-2xl font-semibold">{{ places.length }}개</p>
            </div>
          </div>
        </div>

        <div
          class="bg-white rounded-lg shadow-md hover:shadow-lg transition-all p-6"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center"
            >
              <span class="text-xl text-green-600 font-bold">₩</span>
            </div>
            <div>
              <p class="text-gray-600 text-sm">예상 예산</p>
              <p class="text-2xl font-semibold">
                {{ totalBudget.toLocaleString() }}원
              </p>
            </div>
          </div>
        </div>

        <div
          class="bg-white rounded-lg shadow-md hover:shadow-lg transition-all p-6"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 rounded-lg bg-purple-100 flex items-center justify-center"
            >
              <Users class="w-5 h-5 text-purple-600" />
            </div>
            <div>
              <p class="text-gray-600 text-sm">협업자</p>
              <p class="text-2xl font-semibold">나만</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Tags -->
      <div class="mt-4 bg-white rounded-lg shadow-md p-6">
        <h3 class="text-lg font-semibold mb-4">태그</h3>
        <TagSelector
          :selected-tags="tags"
          @update:selectedTags="tags = $event"
        />
      </div>

      <!-- Thumbnail Image -->
      <div class="mt-4 bg-white rounded-lg shadow-md p-6">
        <h3 class="flex items-center gap-2 text-lg font-semibold mb-4">
          <ImageIcon class="w-5 h-5" />
          대표 이미지
        </h3>
        <div class="space-y-3">
          <div
            v-if="thumbnailUrl"
            class="relative w-full h-48 rounded-lg overflow-hidden group"
          >
            <img
              :src="thumbnailUrl"
              alt="여행 계획 대표 이미지"
              class="w-full h-full object-cover"
            />
            <div
              class="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center"
            >
              <button
                @click="removeThumbnail"
                class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 bg-destructive text-destructive-foreground hover:bg-destructive/90 h-9 px-3 bg-red-600 text-white hover:bg-red-700 gap-2"
              >
                <X class="w-4 h-4" />
                이미지 제거
              </button>
            </div>
            <div
              v-if="thumbnailFile"
              class="absolute bottom-2 left-2 bg-black/70 text-white text-xs px-2 py-1 rounded"
            >
              {{ thumbnailFile.name }} ({{
                (thumbnailFile.size / 1024).toFixed(1)
              }}KB)
            </div>
          </div>
          <label
            v-else
            class="flex flex-col items-center justify-center w-full h-48 border-2 border-dashed border-gray-300 rounded-lg cursor-pointer hover:border-purple-500 hover:bg-purple-50 transition-all"
          >
            <div class="flex flex-col items-center justify-center pt-5 pb-6">
              <Upload class="w-10 h-10 mb-3 text-gray-400" />
              <p class="mb-2 text-sm text-gray-600">
                <span class="font-semibold">클릭하여 업로드</span> 또는 드래그 &
                드롭
              </p>
              <p class="text-xs text-gray-500">PNG, JPG, GIF (최대 5MB)</p>
            </div>
            <input
              type="file"
              class="hidden"
              accept="image/*"
              @change="handleImageUpload"
            />
          </label>
          <p class="text-xs text-gray-500">
            💡 커뮤니티에 공유할 때 표시될 대표 이미지입니다
          </p>
        </div>
      </div>
    </div>

    <!-- Map Section -->
    <div class="mb-8 relative h-[600px] rounded-lg overflow-hidden shadow-md">
      <AttractionSearchForm
        @search="handleSearch"
        class="absolute top-4 left-4 z-10 max-w-3xl"
      />
      <KakaoMap :attractions="searchResults" />
    </div>

    <!-- Places -->
    <div class="space-y-4 mb-8">
      <PlaceBlock
        v-for="(place, index) in places"
        :key="place.id"
        :place="place"
        :index="index"
        @update="(updates) => updatePlace(place.id, updates)"
        @delete="() => deletePlace(place.id)"
      />
    </div>

    <!-- Add Place Button -->
    <button
      @click="addPlace"
      class="w-full h-20 border-2 border-dashed border-gray-300 rounded-lg flex items-center justify-center text-gray-500 hover:border-purple-500 hover:bg-purple-50 hover:text-purple-600 transition-all font-medium"
    >
      <Plus class="w-5 h-5 mr-2" />
      장소 추가하기
    </button>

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
