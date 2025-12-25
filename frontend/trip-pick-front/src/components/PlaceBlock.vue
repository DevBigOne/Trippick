<script setup lang="ts">
import { MapPin, Trash2, GripVertical, MessageSquare } from "lucide-vue-next";
import type { Place } from "../types/planner";

defineProps<{
  place: Place;
  index: number;
  editors?: any[];
}>();

const emit = defineEmits<{
  (e: "edit"): void;
  (e: "delete"): void;
}>();

const typeColors: Record<number, string> = {
  12: "bg-blue-100 text-blue-600", // 관광지
  39: "bg-orange-100 text-orange-600", // 식당
  32: "bg-purple-100 text-purple-600", // 숙박
  28: "bg-green-100 text-green-600", // 레포츠
  // Default fallback
  0: "bg-gray-100 text-gray-600",
};

const getTypeName = (id: number) => {
  switch (id) {
    case 12:
      return "관광지";
    case 14:
      return "문화시설";
    case 15:
      return "참사";
    case 25:
      return "여행코스";
    case 28:
      return "레포츠";
    case 32:
      return "숙박";
    case 38:
      return "쇼핑";
    case 39:
      return "음식점";
    default:
      return "기타";
  }
};
</script>

<template>
  <div
    class="bg-white rounded-xl shadow-sm border border-gray-200 relative overflow-hidden group hover:shadow-md transition-all cursor-grab active:cursor-grabbing"
    :class="{ 'ring-2 ring-blue-400 border-transparent': editors && editors.length > 0 }"
    @click="$emit('edit')"
  >
    <!-- Remote Editors Indicator -->
    <div v-if="editors && editors.length > 0" class="absolute top-0 right-0 p-1 flex -space-x-1">
      <div 
        v-for="e in editors" 
        :key="e.sender"
        class="w-5 h-5 rounded-full border border-white overflow-hidden bg-blue-500 shadow-sm"
        :title="`${e.nickname}님이 편집 중`"
      >
        <img v-if="e.profileImage" :src="e.profileImage" class="w-full h-full object-cover" />
        <div v-else class="w-full h-full flex items-center justify-center text-[8px] text-white font-bold">
          {{ e.nickname?.charAt(0) }}
        </div>
      </div>
    </div>

    <!-- Left Stripe (Optional, removed for cleaner look or keep as indicator) -->

    <div class="p-4 flex gap-3">
      <!-- 1. Drag Handle -->
      <div class="mt-1 text-gray-300 hover:text-gray-500">
        <GripVertical class="w-5 h-5 pointer-events-none" />
      </div>

      <!-- 2. Content -->
      <div class="flex-1 min-w-0 space-y-2">
        <!-- Header: Order Badge | Title | Type -->
        <div class="flex items-center gap-2">
          <div
            class="flex items-center justify-center w-6 h-6 rounded-full bg-black text-white text-xs font-bold shrink-0"
          >
            {{ index + 1 }}
          </div>
          <h3 class="font-bold text-gray-800 text-base truncate leading-tight">
            {{ place.name }}
          </h3>
          <span
            :class="`text-[10px] font-bold px-2 py-0.5 rounded-full ${
              typeColors[place.contentTypeId] || typeColors[0]
            }`"
          >
            {{ getTypeName(place.contentTypeId) }}
          </span>
        </div>

        <!-- Address -->
        <div class="flex items-center text-xs text-gray-500 gap-1 truncate">
          <MapPin class="w-3 h-3 shrink-0" />
          {{ place.address }}
        </div>

        <!-- Meta Info (Tags, Cost, Memo) -->
        <div
          class="flex flex-wrap items-center gap-2 pt-1"
          v-if="place.tags?.length || place.cost || place.memo"
        >
          <!-- Cost -->
          <div
            v-if="place.cost"
            class="flex items-center gap-1 px-2 py-0.5 bg-yellow-50 text-yellow-700 rounded-md text-xs font-bold border border-yellow-100"
          >
            <span>₩</span>
            {{ place.cost.toLocaleString() }}
          </div>

          <!-- Memo Indicator -->
          <div
            v-if="place.memo"
            class="flex items-center gap-1 px-2 py-0.5 bg-gray-50 text-gray-600 rounded-md text-xs border border-gray-100 truncate max-w-[150px]"
            title="메모가 있습니다"
          >
            <MessageSquare class="w-3 h-3" />
            <span class="truncate">{{ place.memo }}</span>
          </div>

          <!-- Tags (Limit display to 1-2 items) -->
          <div
            v-for="tag in place.tags?.slice(0, 3)"
            :key="tag"
            class="flex items-center text-xs font-medium text-blue-500 bg-blue-50 px-1.5 py-0.5 rounded-md"
          >
            #{{ tag }}
          </div>
        </div>
      </div>

      <!-- 3. Actions -->
      <div class="flex flex-col gap-1 items-end">
        <button
          @click.stop="$emit('delete')"
          class="p-1.5 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-colors"
        >
          <Trash2 class="w-4 h-4" />
        </button>
      </div>
    </div>
  </div>
</template>
