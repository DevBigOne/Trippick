<template>
  <div
    class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm"
    @click.self="$emit('close')"
  >
    <div
      class="bg-white rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden flex flex-col max-h-[90vh] animate-scale-up"
    >
      <!-- 헤더 (이미지 및 제목) -->
      <div class="relative h-48 bg-gray-200">
        <img
          :src="
            place.imageUrl ||
            place.firstImage ||
            '/images/no-image-placeholder.png'
          "
          @error="handleImageError"
          class="w-full h-full object-cover"
        />
        <div
          class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent flex flex-col justify-end p-4"
        >
          <h2 class="text-xl font-bold text-white">
            {{ place.name || place.title }}
          </h2>
          <p class="text-white/80 text-sm flex items-center gap-1">
            <MapPin class="w-3 h-3" />
            {{ place.address || place.addr1 }}
          </p>
        </div>
        <button
          @click="$emit('close')"
          class="absolute top-4 right-4 p-1 bg-black/20 hover:bg-black/40 text-white rounded-full transition-colors"
        >
          <X class="w-5 h-5" />
        </button>
      </div>

      <!-- 콘텐츠 영역 (스크롤 가능) -->
      <div class="flex-1 overflow-y-auto p-5 space-y-6">
        <!-- 일정 선택 (추가 모드일 때만 표시) -->
        <div v-if="!isEditMode && days && days.length > 0" class="space-y-2">
          <label
            class="text-xs font-bold text-gray-500 uppercase tracking-wider"
            >일정 선택</label
          >
          <div class="relative">
            <select
              v-model="selectedDayIndex"
              class="w-full appearance-none pl-4 pr-10 py-3 bg-gray-50 border border-gray-200 rounded-xl text-sm font-bold text-gray-700 outline-none focus:border-blue-500 focus:bg-white transition-all cursor-pointer"
            >
              <option
                v-for="(day, idx) in days"
                :key="day.dayNumber"
                :value="idx"
              >
                Day {{ day.dayNumber }} ({{ day.date || "날짜 미정" }})
              </option>
            </select>
            <ChevronDown
              class="absolute right-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500 pointer-events-none"
            />
          </div>
        </div>

        <!-- 태그 선택 -->
        <div class="space-y-2">
          <label
            class="text-xs font-bold text-gray-500 uppercase tracking-wider"
            >태그 선택</label
          >
          <TagSelector
            :selected-tags="localTags"
            @update:selectedTags="localTags = $event"
            mode="all"
          />
        </div>

        <!-- 예상 비용 -->
        <div class="grid grid-cols-2 gap-4">
          <div class="space-y-1">
            <label
              class="text-xs font-bold text-gray-500 uppercase tracking-wider"
              >예상 비용</label
            >
            <div class="relative">
              <span
                class="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-sm"
                >₩</span
              >
              <input
                v-model="localCost"
                type="number"
                placeholder="0"
                class="w-full pl-7 pr-3 py-2 bg-gray-50 rounded-xl text-sm font-bold border border-transparent focus:bg-white focus:border-blue-200 focus:outline-none transition-all text-right text-slate-900"
              />
            </div>
          </div>
          <!-- (선택 사항) 시간 입력 필드가 필요한 경우 여기에 추가 -->
        </div>

        <!-- 메모 -->
        <div class="space-y-1">
          <label
            class="text-xs font-bold text-gray-500 uppercase tracking-wider"
            >메모</label
          >
          <textarea
            v-model="localMemo"
            rows="3"
            placeholder="이 장소에 대한 메모를 남겨주세요 (예: 꼭 먹어보기, 3시 입장 마감)"
            class="w-full p-3 bg-gray-50 rounded-xl text-sm border border-transparent focus:bg-white focus:border-blue-200 focus:outline-none transition-all resize-none text-slate-900 font-medium"
          ></textarea>
        </div>
      </div>

      <!-- 하단 버튼 영역 -->
      <div class="p-4 bg-gray-50 border-t border-gray-100 flex gap-2">
        <button
          @click="$emit('close')"
          class="flex-1 py-3 text-sm font-bold text-gray-600 bg-white border border-gray-200 rounded-xl hover:bg-gray-50 transition-colors"
        >
          취소
        </button>
        <button
          @click="save"
          class="flex-2 flex-[2] py-3 text-sm font-bold text-white bg-blue-600 rounded-xl hover:bg-blue-700 shadow-md hover:shadow-lg transition-all"
        >
          {{ isEditMode ? "일정 수정하기" : "일정에 추가하기" }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { X, MapPin, ChevronDown } from "lucide-vue-next";
import TagSelector from "../TagSelector.vue";

const props = defineProps<{
  place: any;
  isEditMode?: boolean;
  days?: any[]; // DayPlan 배열
  initialDayIndex?: number;
}>();

const emit = defineEmits(["close", "save"]);

const localCost = ref(0);
const localMemo = ref("");
const localTags = ref<string[]>([]);
const selectedDayIndex = ref(0);

// 모달이 열리거나 장소가 변경될 때 props 데이터를 로컬 상태와 동기화
import { watch } from "vue";
watch(
  () => props.place,
  (newPlace) => {
    if (newPlace) {
      localCost.value = newPlace.cost || 0;
      localMemo.value = newPlace.memo || "";
      localTags.value = newPlace.tags ? [...newPlace.tags] : [];
      // Day 인덱스 초기화 (또는 초기값으로 설정)
      selectedDayIndex.value = props.initialDayIndex || 0;
    }
  },
  { immediate: true }
);

const save = () => {
  emit("save", {
    ...props.place,
    cost: localCost.value,
    memo: localMemo.value,
    tags: localTags.value,
    targetDayIndex: selectedDayIndex.value, // 선택된 Day 반환
  });
};

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src = "/images/no-image-placeholder.png";
  target.onerror = null;
};
</script>

<style scoped>
.animate-scale-up {
  animation: scaleUp 0.2s ease-out;
}
@keyframes scaleUp {
  from {
    transform: scale(0.95);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}
</style>
