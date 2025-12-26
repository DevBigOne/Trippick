<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { listSidos, listGuguns, listContentTypes } from "../../api/attraction";
import {
  MapPin,
  Navigation,
  Grid,
  Search,
  ChevronDown,
  RefreshCcw,
  Check,
} from "lucide-vue-next";
import { useClickOutside } from "@/composables/useClickOutside";

const emit = defineEmits(["search", "reset"]);

// [State]
const sidoCode = ref<number | null>(null);
const gugunCode = ref<number | null>(null);
const contentTypeId = ref<number | null>(null);
const keyword = ref("");

const sidos = ref<{ code: number; name: string }[]>([]);
const guguns = ref<{ code: number; name: string }[]>([]);
const contentTypes = ref<{ id: number; name: string }[]>([]);

// 드롭다운 개별 오픈 상태
const activeDropdown = ref<string | null>(null);
const sidoRef = ref(null);
const gugunRef = ref(null);
const typeRef = ref(null);

useClickOutside(sidoRef, () => { if (activeDropdown.value === 'sido') activeDropdown.value = null; });
useClickOutside(gugunRef, () => { if (activeDropdown.value === 'gugun') activeDropdown.value = null; });
useClickOutside(typeRef, () => { if (activeDropdown.value === 'type') activeDropdown.value = null; });

const toggleDropdown = (name: string) => {
  activeDropdown.value = activeDropdown.value === name ? null : name;
};

// [Computed Labels]
const currentSidoLabel = computed(() => {
  const found = sidos.value.find(s => s.code === sidoCode.value);
  return found ? formatSidoName(found.name) : "지역";
});

const currentGugunLabel = computed(() => {
  const found = guguns.value.find(g => g.code === gugunCode.value);
  return found ? found.name : "세부";
});

const currentTypeLabel = computed(() => {
  const found = contentTypes.value.find(t => t.id === contentTypeId.value);
  return found ? found.name : "타입";
});

// 시도 이름 포맷팅 함수
const formatSidoName = (name: string) => {
  if (name.length === 4) return name.charAt(0) + name.charAt(2);
  return name.substring(0, 2);
};

// 데이터 로드
const loadSidos = async () => {
  try {
    const { data } = await listSidos();
    sidos.value = data;
  } catch (error) { console.error(error); }
};

const selectSido = async (code: number | null) => {
  sidoCode.value = code;
  gugunCode.value = null;
  guguns.value = [];
  activeDropdown.value = null;

  if (code) {
    try {
      const { data } = await listGuguns(code);
      guguns.value = data;
    } catch (error) { console.error(error); }
  }
};

const selectGugun = (code: number | null) => {
  gugunCode.value = code;
  activeDropdown.value = null;
};

const selectType = (id: number | null) => {
  contentTypeId.value = id;
  activeDropdown.value = null;
};

const loadContentTypes = async () => {
  try {
    const { data } = await listContentTypes();
    contentTypes.value = data.filter((type: { id: number }) => type.id !== 25);
  } catch (error) { console.error(error); }
};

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
  guguns.value = [];
  emit("reset");
};

onMounted(() => {
  loadSidos();
  loadContentTypes();
});
</script>

<template>
  <div class="flex flex-col bg-white/95 backdrop-blur-xl rounded-2xl shadow-2xl ring-1 ring-black/5 p-3 w-full z-50 gap-3">
    <!-- Row 1: Filters (Custom Dropdowns) -->
    <div class="flex items-center gap-2">
      
      <!-- 1. 시도 선택 -->
      <div class="relative flex-1" ref="sidoRef">
        <button 
          @click="toggleDropdown('sido')"
          class="w-full px-3 py-2 bg-slate-50 hover:bg-slate-100 rounded-xl transition-all border border-slate-100 flex flex-col items-start gap-0.5"
        >
          <div class="flex items-center gap-1">
            <MapPin class="w-3 h-3 text-slate-400" />
            <span class="text-[10px] font-black text-slate-400 uppercase tracking-wider">지역</span>
          </div>
          <div class="flex items-center justify-between w-full">
            <span class="text-sm font-bold text-slate-700 truncate">{{ currentSidoLabel }}</span>
            <ChevronDown class="w-3.5 h-3.5 text-slate-300 transition-transform" :class="{'rotate-180': activeDropdown === 'sido'}" />
          </div>
        </button>

        <transition name="dropdown">
          <div v-if="activeDropdown === 'sido'" class="absolute left-0 mt-2 w-48 bg-white rounded-2xl shadow-2xl border border-slate-100 py-2 z-[100] ring-1 ring-black/5 max-h-60 overflow-y-auto scrollbar-hide">
            <button @click="selectSido(null)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="sidoCode === null ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              전체 <Check v-if="sidoCode === null" class="w-3.5 h-3.5" />
            </button>
            <button v-for="sido in sidos" :key="sido.code" @click="selectSido(sido.code)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="sidoCode === sido.code ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              {{ formatSidoName(sido.name) }} <Check v-if="sidoCode === sido.code" class="w-3.5 h-3.5" />
            </button>
          </div>
        </transition>
      </div>

      <!-- 2. 구군 선택 -->
      <div class="relative flex-1" ref="gugunRef">
        <button 
          @click="toggleDropdown('gugun')"
          :disabled="!sidoCode"
          class="w-full px-3 py-2 bg-slate-50 hover:bg-slate-100 rounded-xl transition-all border border-slate-100 flex flex-col items-start gap-0.5 disabled:opacity-40 disabled:cursor-not-allowed"
        >
          <div class="flex items-center gap-1">
            <Navigation class="w-3 h-3 text-slate-400" />
            <span class="text-[10px] font-black text-slate-400 uppercase tracking-wider">세부</span>
          </div>
          <div class="flex items-center justify-between w-full">
            <span class="text-sm font-bold text-slate-700 truncate">{{ currentGugunLabel }}</span>
            <ChevronDown class="w-3.5 h-3.5 text-slate-300 transition-transform" :class="{'rotate-180': activeDropdown === 'gugun'}" />
          </div>
        </button>

        <transition name="dropdown">
          <div v-if="activeDropdown === 'gugun'" class="absolute left-0 mt-2 w-48 bg-white rounded-2xl shadow-2xl border border-slate-100 py-2 z-[100] ring-1 ring-black/5 max-h-60 overflow-y-auto scrollbar-hide">
            <button @click="selectGugun(null)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="gugunCode === null ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              전체 <Check v-if="gugunCode === null" class="w-3.5 h-3.5" />
            </button>
            <button v-for="gugun in guguns" :key="gugun.code" @click="selectGugun(gugun.code)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="gugunCode === gugun.code ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              {{ gugun.name }} <Check v-if="gugunCode === gugun.code" class="w-3.5 h-3.5" />
            </button>
          </div>
        </transition>
      </div>

      <!-- 3. 타입 선택 -->
      <div class="relative flex-1" ref="typeRef">
        <button 
          @click="toggleDropdown('type')"
          class="w-full px-3 py-2 bg-slate-50 hover:bg-slate-100 rounded-xl transition-all border border-slate-100 flex flex-col items-start gap-0.5"
        >
          <div class="flex items-center gap-1">
            <Grid class="w-3 h-3 text-slate-400" />
            <span class="text-[10px] font-black text-slate-400 uppercase tracking-wider">타입</span>
          </div>
          <div class="flex items-center justify-between w-full">
            <span class="text-sm font-bold text-slate-700 truncate">{{ currentTypeLabel }}</span>
            <ChevronDown class="w-3.5 h-3.5 text-slate-300 transition-transform" :class="{'rotate-180': activeDropdown === 'type'}" />
          </div>
        </button>

        <transition name="dropdown">
          <div v-if="activeDropdown === 'type'" class="absolute right-0 mt-2 w-48 bg-white rounded-2xl shadow-2xl border border-slate-100 py-2 z-[100] ring-1 ring-black/5 max-h-60 overflow-y-auto scrollbar-hide">
            <button @click="selectType(null)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="contentTypeId === null ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              전체 <Check v-if="contentTypeId === null" class="w-3.5 h-3.5" />
            </button>
            <button v-for="type in contentTypes" :key="type.id" @click="selectType(type.id)" class="w-full px-4 py-2.5 text-left text-sm font-bold hover:bg-slate-50 flex items-center justify-between" :class="contentTypeId === type.id ? 'text-blue-600 bg-blue-50' : 'text-slate-600'">
              {{ type.name }} <Check v-if="contentTypeId === type.id" class="w-3.5 h-3.5" />
            </button>
          </div>
        </transition>
      </div>
    </div>

    <!-- Row 2: Keyword Input & Button -->
    <div class="flex gap-2">
      <div class="relative flex-1 px-4 py-3 bg-slate-50 hover:bg-slate-100 border border-slate-100 transition-colors rounded-xl flex items-center gap-3 shadow-inner">
        <Search class="w-4 h-4 text-slate-400 shrink-0" />
        <input v-model="keyword" placeholder="검색어를 입력하세요..." class="w-full bg-transparent text-sm font-bold text-slate-900 placeholder:text-slate-300 focus:outline-none" @keyup.enter="search" />
      </div>
      <button @click="search" class="px-6 rounded-xl bg-slate-900 text-white font-black text-sm shadow-lg hover:bg-slate-800 active:scale-95 transition-all">검색</button>
      <button @click="reset" class="px-3 rounded-xl bg-blue-50 text-blue-600 hover:bg-blue-100 transition-all flex items-center justify-center active:scale-95 border border-blue-100" title="초기화"><RefreshCcw class="w-4 h-4" /></button>
    </div>
  </div>
</template>

<style scoped>
.dropdown-enter-active, .dropdown-leave-active { transition: all 0.2s ease-out; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(-10px); }
.scrollbar-hide::-webkit-scrollbar { display: none; }
</style>