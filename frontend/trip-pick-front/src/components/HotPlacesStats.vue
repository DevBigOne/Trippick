<script setup lang="ts">
import {
  TrendingUp,
  MapPin,
  FileText,
  RefreshCw,
  Clock,
} from "lucide-vue-next";
import {
  useHotPlacesStats,
  formatLastUpdated,
} from "../composables/useHotPlaces";

defineProps<{
  limit?: number;
}>();

const { stats, isLoading, error, lastUpdated, refresh } = useHotPlacesStats();
</script>

<template>
  <div
    v-if="isLoading && !stats"
    class="bg-white rounded-lg shadow-lg border-0 overflow-hidden"
  >
    <div class="p-6 pt-6">
      <div class="flex items-center justify-center py-8">
        <RefreshCw class="w-6 h-6 text-gray-400 animate-spin" />
      </div>
    </div>
  </div>

  <div
    v-else-if="error"
    class="bg-red-50 rounded-lg shadow-lg border-0 overflow-hidden"
  >
    <div class="p-6 pt-6">
      <div class="text-center py-4">
        <p class="text-red-600 mb-2">{{ error }}</p>
        <button
          @click="refresh"
          class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-9 px-3"
        >
          <RefreshCw class="w-4 h-4 mr-2" />
          다시 시도
        </button>
      </div>
    </div>
  </div>

  <div
    v-else
    class="bg-gradient-to-br from-blue-50 to-purple-50 rounded-lg shadow-lg border-0 overflow-hidden"
  >
    <div class="p-6 pt-6">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-semibold text-gray-700">📊 실시간 통계</h3>
        <div class="flex items-center gap-2">
          <div
            v-if="lastUpdated"
            class="flex items-center gap-1 text-xs text-gray-500"
          >
            <Clock class="w-3 h-3" />
            <span>{{ formatLastUpdated(lastUpdated) }}</span>
          </div>
          <button
            @click="refresh"
            :disabled="isLoading"
            class="inline-flex items-center justify-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 hover:bg-accent hover:text-accent-foreground h-8 w-8 p-0"
          >
            <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': isLoading }" />
          </button>
        </div>
      </div>

      <div class="grid grid-cols-3 gap-4">
        <div class="bg-white rounded-lg p-4 shadow-sm">
          <div class="flex items-center gap-2 mb-2">
            <FileText class="w-5 h-5 text-blue-500" />
            <p class="text-xs text-gray-600">총 여행계획</p>
          </div>
          <p
            class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
          >
            {{ stats?.totalPlans.toLocaleString() }}
          </p>
        </div>

        <div class="bg-white rounded-lg p-4 shadow-sm">
          <div class="flex items-center gap-2 mb-2">
            <MapPin class="w-5 h-5 text-green-500" />
            <p class="text-xs text-gray-600">등록된 장소</p>
          </div>
          <p
            class="text-2xl font-bold bg-gradient-to-r from-green-600 to-teal-600 bg-clip-text text-transparent"
          >
            {{ stats?.totalPlaces.toLocaleString() }}
          </p>
        </div>

        <div class="bg-white rounded-lg p-4 shadow-sm">
          <div class="flex items-center gap-2 mb-2">
            <TrendingUp class="w-5 h-5 text-orange-500" />
            <p class="text-xs text-gray-600">인기 지역</p>
          </div>
          <p class="text-sm font-semibold text-gray-700 truncate">
            {{ stats?.topRegion || "-" }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
