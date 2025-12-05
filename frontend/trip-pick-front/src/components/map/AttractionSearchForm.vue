<template>
  <div class="bg-white p-4 rounded-lg shadow-md flex flex-wrap gap-2 items-center z-10">
    <!-- 시도 선택 -->
    <select
      v-model="sidoCode"
      @change="onSidoChange"
      class="border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
    >
      <option :value="null">시도 선택</option>
      <option v-for="sido in sidos" :key="sido.code" :value="sido.code">
        {{ sido.name }}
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
      <option value="12">관광지</option>
      <option value="14">문화시설</option>
      <option value="15">축제공연행사</option>
      <option value="25">여행코스</option>
      <option value="28">레포츠</option>
      <option value="32">숙박</option>
      <option value="38">쇼핑</option>
      <option value="39">음식점</option>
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
import { ref, onMounted } from 'vue';
// import axios from 'axios'; // TODO: use configured axios instance

const emit = defineEmits(['search']);

const sidoCode = ref<number | null>(null);
const gugunCode = ref<number | null>(null);
const contentTypeId = ref<number | null>(null);
const keyword = ref('');

const sidos = ref<{ code: number; name: string }[]>([]);
const guguns = ref<{ code: number; name: string }[]>([]);

// 시도 목록 로드 (Mock Data or API)
const loadSidos = async () => {
  // TODO: Replace with actual API call
  // const response = await axios.get('/api/attractions/sido');
  // sidos.value = response.data;

  // Temporary Mock Data
  sidos.value = [
    { code: 1, name: '서울' },
    { code: 2, name: '인천' },
    { code: 3, name: '대전' },
    { code: 4, name: '대구' },
    { code: 5, name: '광주' },
    { code: 6, name: '부산' },
    { code: 7, name: '울산' },
    { code: 8, name: '세종' },
    { code: 31, name: '경기' },
    { code: 32, name: '강원' },
  ];
};

// 시도 변경 시 구군 목록 로드
const onSidoChange = async () => {
  gugunCode.value = null;
  if (!sidoCode.value) {
    guguns.value = [];
    return;
  }

  // TODO: Replace with actual API call
  // const response = await axios.get(`/api/attractions/gugun/${sidoCode.value}`);
  // guguns.value = response.data;

  // Temporary Mock Data
  guguns.value = [
    { code: 1, name: '강남구' },
    { code: 2, name: '강동구' },
    { code: 3, name: '강북구' },
  ];
};

const search = () => {
  emit('search', {
    sidoCode: sidoCode.value,
    gugunCode: gugunCode.value,
    contentTypeId: contentTypeId.value,
    keyword: keyword.value,
  });
};

onMounted(() => {
  loadSidos();
});
</script>
