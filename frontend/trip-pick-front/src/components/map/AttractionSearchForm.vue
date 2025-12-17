<template>
  <div
    class="flex flex-col bg-white/95 backdrop-blur-xl rounded-2xl shadow-2xl ring-1 ring-black/5 p-3 w-full z-50 gap-3"
  >
    <!-- Row 1: Filters (Sido, Gugun, Type) -->
    <div class="flex items-center gap-2">
      <!-- 1. 시도 선택 -->
      <div
        class="relative group px-3 py-1.5 flex-1 bg-gray-50 hover:bg-gray-100 rounded-xl transition-colors cursor-pointer border border-gray-100"
      >
        <div class="flex items-center gap-1.5 mb-0.5">
          <MapPin class="w-3 h-3 text-gray-500" />
          <label
            for="sido-select"
            class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer"
            >지역</label
          >
        </div>
        <div class="relative flex items-center">
          <select
            id="sido-select"
            v-model="sidoCode"
            @change="onSidoChange"
            class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-4 relative z-10 py-0.5"
          >
            <option :value="null">전체</option>
            <option v-for="sido in sidos" :key="sido.code" :value="sido.code">
              {{ formatSidoName(sido.name) }}
            </option>
          </select>
          <ChevronDown
            class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none"
          />
        </div>
      </div>

      <!-- 2. 구군 선택 -->
      <div
        class="relative group px-3 py-1.5 flex-1 bg-gray-50 hover:bg-gray-100 rounded-xl transition-colors cursor-pointer border border-gray-100"
      >
        <div class="flex items-center gap-1.5 mb-0.5">
          <Navigation class="w-3 h-3 text-gray-500" />
          <label
            for="gugun-select"
            class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer"
            >세부</label
          >
        </div>
        <div class="relative flex items-center">
          <select
            id="gugun-select"
            v-model="gugunCode"
            class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-4 relative z-10 py-0.5 disabled:text-gray-400 disabled:cursor-not-allowed"
            :disabled="!sidoCode"
          >
            <option :value="null">전체</option>
            <option
              v-for="gugun in guguns"
              :key="gugun.code"
              :value="gugun.code"
            >
              {{ gugun.name }}
            </option>
          </select>
          <ChevronDown
            class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none"
          />
        </div>
      </div>

      <!-- 3. 타입 선택 -->
      <div
        class="relative group px-3 py-1.5 flex-1 bg-gray-50 hover:bg-gray-100 rounded-xl transition-colors cursor-pointer border border-gray-100"
      >
        <div class="flex items-center gap-1.5 mb-0.5">
          <Grid class="w-3 h-3 text-gray-500" />
          <label
            for="type-select"
            class="text-[10px] font-bold text-gray-500 uppercase tracking-wider cursor-pointer"
            >타입</label
          >
        </div>
        <div class="relative flex items-center">
          <select
            id="type-select"
            v-model="contentTypeId"
            class="w-full bg-transparent text-sm font-bold text-gray-800 focus:outline-none appearance-none cursor-pointer truncate pr-4 relative z-10 py-0.5"
          >
            <option :value="null">전체</option>
            <option
              v-for="type in contentTypes"
              :key="type.id"
              :value="type.id"
            >
              {{ type.name }}
            </option>
          </select>
          <ChevronDown
            class="w-3 h-3 text-gray-400 absolute right-0 top-1/2 -translate-y-1/2 z-0 pointer-events-none"
          />
        </div>
      </div>
    </div>

    <!-- Row 2: Keyword Input & Button -->
    <div class="flex gap-2">
      <div
        class="relative flex-1 px-4 py-2 bg-gray-50 hover:bg-gray-100 border border-gray-100 transition-colors rounded-xl flex items-center gap-3"
      >
        <Search class="w-4 h-4 text-gray-500 shrink-0" />
        <input
          id="keyword-input"
          type="text"
          v-model="keyword"
          placeholder="검색어를 입력하세요 (예: 공원, 해변)"
          class="w-full bg-transparent text-sm font-bold text-gray-800 placeholder:text-gray-400 focus:outline-none"
          @keyup.enter="search"
        />
      </div>

      <!-- 검색 버튼 -->
      <button
        @click="search"
        class="px-6 rounded-xl bg-gray-900 text-white font-bold text-sm shadow-md hover:bg-black hover:shadow-lg transform active:scale-95 transition-all duration-200"
      >
        검색
      </button>

      <!-- 초기화 버튼 -->
      <button
        @click="reset"
        class="px-3 rounded-xl bg-blue-100 text-blue-600 font-bold text-sm shadow-sm hover:bg-blue-200 transition-all flex items-center justify-center transform active:scale-95 duration-200 border border-blue-200"
        title="검색 조건 초기화"
      >
        <RefreshCcw class="w-4 h-4" />
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { listSidos, listGuguns, listContentTypes } from "../../api/attraction";
import {
  MapPin,
  Navigation,
  Grid,
  Search,
  ChevronDown,
  RefreshCcw,
} from "lucide-vue-next";

const emit = defineEmits(["search", "reset"]);
// [State]
const sidoCode = ref<number | null>(null);
const gugunCode = ref<number | null>(null);
const contentTypeId = ref<number | null>(null);
const keyword = ref("");

const sidos = ref<{ code: number; name: string }[]>([]);
const guguns = ref<{ code: number; name: string }[]>([]);
const contentTypes = ref<{ id: number; name: string }[]>([]);

// [Methods] 데이터 포맷팅 및 로드
// 시도 이름 포맷팅 함수
const formatSidoName = (name: string) => {
  // 4글자인 경우 (예: 충청북도 -> 충북, 경상남도 -> 경남)
  if (name.length === 4) {
    return name.charAt(0) + name.charAt(2);
  }
  // 그 외 (예: 서울특별시 -> 서울, 경기도 -> 경기, 강원도 -> 강원, 제주특별자치도 -> 제주)
  return name.substring(0, 2);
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
    contentTypes.value = data.filter((type: { id: number }) => type.id !== 25);
  } catch (error) {
    console.error("관광지 타입 목록 로드 실패:", error);
  }
};

// [Methods] 이벤트 핸들러 (검색, 초기화)
const search = () => {
  emit("search", {
    sidoCode: sidoCode.value,
    gugunCode: gugunCode.value,
    contentTypeId: contentTypeId.value,
    keyword: keyword.value,
  });
};

const reset = () => {
  sidoCode.value = null;
  gugunCode.value = null;
  contentTypeId.value = null;
  keyword.value = "";
  emit("reset");
};

// [Lifecycle]
onMounted(() => {
  loadSidos();
  loadContentTypes();
});
</script>
