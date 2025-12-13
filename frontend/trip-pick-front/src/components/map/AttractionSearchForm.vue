<template>
  <div
    class="flex items-center bg-white/90 backdrop-blur-xl rounded-full shadow-2xl ring-1 ring-black/5 p-1 w-full z-50"
  >
    <!-- 1. 시도 선택 -->
    <div class="relative group px-4 py-2 flex-1 hover:bg-gray-50 rounded-l-full transition-colors cursor-pointer border-r border-gray-200">
      <div class="flex items-center gap-2 mb-0.5">
        <MapPin class="w-3 h-3 text-gray-500" />
        <label for="sido-select" class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer">지역</label>
      </div>
      <div class="relative flex items-center">
        <select
          id="sido-select"
          v-model="sidoCode"
          @change="onSidoChange"
          class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-6 relative z-10 py-1"
        >
          <option :value="null">전체</option>
          <option v-for="sido in sidos" :key="sido.code" :value="sido.code">
            {{ formatSidoName(sido.name) }}
          </option>
        </select>
        <ChevronDown class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none" />
      </div>
    </div>

    <!-- Divider -->
    <div class="w-px h-8 bg-gray-200 shrink-0"></div>

    <!-- 2. 구군 선택 -->
    <div class="relative group px-4 py-2 flex-1 hover:bg-gray-50 transition-colors cursor-pointer border-r border-gray-200">
      <div class="flex items-center gap-2 mb-0.5">
        <Navigation class="w-3 h-3 text-gray-500" />
        <label for="gugun-select" class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer">세부 지역</label>
      </div>
      <div class="relative flex items-center">
        <select
          id="gugun-select"
          v-model="gugunCode"
          class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-6 relative z-10 py-1 disabled:text-gray-400 disabled:cursor-not-allowed"
          :disabled="!sidoCode"
        >
          <option :value="null">전체</option>
          <option v-for="gugun in guguns" :key="gugun.code" :value="gugun.code">
            {{ gugun.name }}
          </option>
        </select>
        <ChevronDown class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none" />
      </div>
    </div>

    <!-- Divider -->
    <div class="w-px h-8 bg-gray-200 shrink-0"></div>

    <!-- 3. 타입 선택 -->
    <div class="relative group px-4 py-2 flex-1 hover:bg-gray-50 transition-colors cursor-pointer border-r border-gray-200">
      <div class="flex items-center gap-2 mb-0.5">
        <Grid class="w-3 h-3 text-gray-500" />
        <label for="type-select" class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer">타입</label>
      </div>
      <div class="relative flex items-center">
        <select
          id="type-select"
          v-model="contentTypeId"
          class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-6 relative z-10 py-1"
        >
          <option :value="null">모든 타입</option>
          <option v-for="type in contentTypes" :key="type.id" :value="type.id">
            {{ type.name }}
          </option>
        </select>
        <ChevronDown class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none" />
      </div>
    </div>

    <!-- Divider -->
    <div class="w-px h-8 bg-gray-200 shrink-0"></div>

    <!-- 4. 검색어 입력 -->
    <div class="relative flex-[1.5] px-4 py-2 hover:bg-gray-50 transition-colors rounded-r-full">
      <div class="flex items-center gap-2 mb-0.5">
        <Search class="w-3 h-3 text-gray-500" />
        <label for="keyword-input" class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer">검색어</label>
      </div>
      <input
        id="keyword-input"
        type="text"
        v-model="keyword"
        placeholder="예: 맛집, 해변"
        class="w-full bg-transparent text-sm font-bold text-gray-800 placeholder:text-gray-300 focus:outline-none py-1"
        @keyup.enter="search"
      />
    </div>

    <!-- 검색 버튼 (원형) -->
    <button
      @click="search"
      class="w-10 h-10 rounded-full bg-gradient-to-r from-blue-500 to-blue-600 text-white flex items-center justify-center shrink-0 hover:shadow-lg transform hover:scale-105 transition-all duration-200 mr-1"
      title="검색"
    >
      <Search class="w-4 h-4" />
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { listSidos, listGuguns, listContentTypes } from "../../api/attraction";
import { MapPin, Navigation, Grid, Search, ChevronDown } from "lucide-vue-next";

const emit = defineEmits(["search"]);

const sidoCode = ref<number | null>(null);
const gugunCode = ref<number | null>(null);
const contentTypeId = ref<number | null>(null);
const keyword = ref("");

const sidos = ref<{ code: number; name: string }[]>([]);
const guguns = ref<{ code: number; name: string }[]>([]);
const contentTypes = ref<{ id: number; name: string }[]>([]);

// 시도 이름 포맷팅 함수
const formatSidoName = (name: string) => {
  if (name.includes("특별자치")) {
    return name.substring(0, 2);
  }
  if (name.length === 4) {
    return name.charAt(0) + name.charAt(2);
  }
  return name;
};

// 시도 목록 데이터 로드
const loadSidos = async () => {
  try {
    const { data } = await listSidos();
    sidos.value = data;
  } catch (error) {
    console.error("시도 목록 데이터 로드 실패: ", error);
  }
};

// 시도 변경 시 구군 목록 데이터 로드
const onSidoChange = async () => {
  gugunCode.value = null;
  guguns.value = [];

  if (!sidoCode.value) {
    return;
  }

  try {
    const { data } = await listGuguns(sidoCode.value);
    guguns.value = data;
  } catch (error) {
    console.error("구군 목록 데이터 로드 실패:", error);
  }
};

// 관광지 타입 목록 로드
const loadContentTypes = async () => {
  try {
    const { data } = await listContentTypes();
    contentTypes.value = data;
  } catch (error) {
    console.error("관광지 타입 목록 로드 실패:", error);
  }
};

const search = () => {
  emit("search", {
    sidoCode: sidoCode.value,
    gugunCode: gugunCode.value,
    contentTypeId: contentTypeId.value,
    keyword: keyword.value,
  });
};

onMounted(() => {
  loadSidos();
  loadContentTypes();
});
</script>
