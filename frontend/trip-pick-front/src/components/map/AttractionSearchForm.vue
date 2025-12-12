<template>
  <div
    class="bg-white p-4 rounded-lg shadow-md flex flex-wrap gap-2 items-center z-10"
  >
    <!-- 시도 선택 -->
    <select
      v-model="sidoCode"
      @change="onSidoChange"
      class="border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
    >
      <option :value="null">시도 선택</option>
      <option v-for="sido in sidos" :key="sido.code" :value="sido.code">
        {{ formatSidoName(sido.name) }}
      </option>
    </select>

    <!-- 구군 선택 -->
    <select
      v-model="gugunCode"
      class="border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
      :disabled="!sidoCode"
    >
      <option :value="null">구군 선택</option>
      <option v-for="gugun in guguns" :key="gugun.code" :value="gugun.code">
        {{ gugun.name }}
      </option>
    </select>

    <!-- 관광지 타입 선택 -->
    <select
      v-model="contentTypeId"
      class="border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
    >
      <option :value="null">모든 타입</option>
      <option v-for="type in contentTypes" :key="type.id" :value="type.id">
        {{ type.name }}
      </option>
    </select>

    <!-- 검색어 입력 -->
    <input
      type="text"
      v-model="keyword"
      placeholder="검색어를 입력하세요"
      class="border border-gray-300 rounded px-3 py-2 text-sm flex-grow focus:outline-none focus:ring-2 focus:ring-blue-500"
      @keyup.enter="search"
    />

    <!-- 검색 버튼 -->
    <button
      @click="search"
      class="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700 transition-colors"
    >
      검색
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { listSidos, listGuguns, listContentTypes } from "../../api/attraction";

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
  // '특별자치'가 포함된 경우 (서울, 부산 등 2글자는 그대로 유지됨)
  // 세종특별자치시 -> 세종, 제주특별자치도 -> 제주, 강원특별자치도 -> 강원
  if (name.includes("특별자치")) {
    return name.substring(0, 2);
  }

  // 4글자인 경우 (도 단위)
  // 예: 충청북도 -> 충북, 경상남도 -> 경남
  if (name.length === 4) {
    return name.charAt(0) + name.charAt(2);
  }

  // 그 외 (서울, 부산, 대구 등 2글자)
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
