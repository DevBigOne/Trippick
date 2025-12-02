<script setup lang="ts">
import { MapPin, Trash2, GripVertical } from "lucide-vue-next";
import type { Place } from "../types/planner";

defineProps<{
  place: Place;
  index: number;
}>();

const emit = defineEmits<{
  (e: "update", updates: Partial<Place>): void;
  (e: "delete"): void;
}>();

const typeColors: Record<string, string> = {
  attraction: "from-blue-500 to-cyan-500",
  accommodation: "from-purple-500 to-pink-500",
  restaurant: "from-orange-500 to-red-500",
  activity: "from-green-500 to-emerald-500",
};

const updateName = (e: Event) => {
  emit("update", { name: (e.target as HTMLInputElement).value });
};

const updateType = (e: Event) => {
  emit("update", {
    type: (e.target as HTMLSelectElement).value as Place["type"],
  });
};

const updateLocation = (e: Event) => {
  emit("update", { location: (e.target as HTMLInputElement).value });
};

const updateBudget = (e: Event) => {
  emit("update", { budget: Number((e.target as HTMLInputElement).value) });
};

const updateNotes = (e: Event) => {
  emit("update", { notes: (e.target as HTMLTextAreaElement).value });
};
</script>

<template>
  <div
    class="bg-white rounded-lg shadow-sm border border-gray-200 relative overflow-hidden hover:shadow-lg transition-all"
  >
    <div
      :class="`absolute top-0 left-0 w-1 h-full bg-gradient-to-b ${
        typeColors[place.type]
      }`"
    ></div>

    <div class="p-6 pl-8">
      <div class="flex items-start gap-4">
        <div class="cursor-move mt-2">
          <GripVertical class="w-5 h-5 text-gray-400" />
        </div>

        <div class="flex-1 space-y-4">
          <div class="flex items-center gap-3">
            <div
              :class="`w-10 h-10 rounded-lg bg-gradient-to-br ${
                typeColors[place.type]
              } flex items-center justify-center text-white font-bold`"
            >
              {{ index + 1 }}
            </div>
            <input
              type="text"
              placeholder="장소 이름"
              :value="place.name"
              @input="updateName"
              class="text-lg flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
            />
            <select
              :value="place.type"
              @change="updateType"
              class="w-32 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500 bg-white"
            >
              <option value="attraction">관광지</option>
              <option value="accommodation">숙박</option>
              <option value="restaurant">맛집</option>
              <option value="activity">액티비티</option>
            </select>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div class="flex items-center gap-2">
              <MapPin class="w-4 h-4 text-gray-400" />
              <input
                type="text"
                placeholder="위치 정보"
                :value="place.location"
                @input="updateLocation"
                class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              />
            </div>

            <div class="flex items-center gap-2">
              <span class="text-lg text-gray-400">₩</span>
              <input
                type="number"
                placeholder="예상 비용 (원)"
                :value="place.budget || ''"
                @input="updateBudget"
                class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
              />
            </div>
          </div>

          <textarea
            placeholder="메모 및 추가 정보..."
            :value="place.notes"
            @input="updateNotes"
            rows="3"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500 resize-none"
          ></textarea>
        </div>

        <button
          @click="emit('delete')"
          class="p-2 text-red-500 hover:text-red-700 hover:bg-red-50 rounded-md transition-colors"
        >
          <Trash2 class="w-4 h-4" />
        </button>
      </div>
    </div>
  </div>
</template>
