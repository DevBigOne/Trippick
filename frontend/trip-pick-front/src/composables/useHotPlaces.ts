import { ref, onMounted, onUnmounted } from "vue";
import {
  fetchHotPlaces,
  fetchHotPlacesRanking,
  fetchHotPlacesStats,
  type HotPlace,
  type HotPlacesStats,
} from "../utils/api";

// 1시간 = 60분 * 60초 * 1000ms
const UPDATE_INTERVAL = 60 * 60 * 1000;

// 개발 모드에서는 더 짧은 간격으로 테스트 (1분)
const DEV_UPDATE_INTERVAL = 60 * 1000;

// 환경에 따라 업데이트 간격 설정
const getUpdateInterval = () => {
  if (import.meta.env) {
    const isDev = import.meta.env.DEV || import.meta.env.MODE === "development";
    return isDev ? DEV_UPDATE_INTERVAL : UPDATE_INTERVAL;
  }
  return UPDATE_INTERVAL;
};

/**
 * 핫플레이스 목록을 가져오고 1시간마다 자동 업데이트하는 Composable
 */
export function useHotPlaces() {
  const hotPlaces = ref<HotPlace[]>([]);
  const isLoading = ref(true);
  const error = ref<string | null>(null);
  const lastUpdated = ref<Date | null>(null);
  let interval: ReturnType<typeof setInterval> | null = null;

  const loadHotPlaces = async () => {
    try {
      isLoading.value = true;
      error.value = null;
      console.log("[useHotPlaces] Loading hot places...");

      const data = await fetchHotPlaces();
      hotPlaces.value = data;
      lastUpdated.value = new Date();

      console.log(
        "[useHotPlaces] Hot places loaded successfully:",
        data.length,
        "places"
      );
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to load hot places";
      error.value = errorMessage;
      console.error("[useHotPlaces] Error:", errorMessage);
    } finally {
      isLoading.value = false;
    }
  };

  onMounted(() => {
    loadHotPlaces();

    interval = setInterval(() => {
      console.log("[useHotPlaces] Auto-updating hot places...");
      loadHotPlaces();
    }, getUpdateInterval());
  });

  onUnmounted(() => {
    if (interval) clearInterval(interval);
  });

  return {
    hotPlaces,
    isLoading,
    error,
    lastUpdated,
    refresh: loadHotPlaces,
  };
}

/**
 * 핫플레이스 순위를 가져오고 1시간마다 자동 업데이트하는 Composable
 */
export function useHotPlacesRanking(limit: number = 16) {
  const ranking = ref<HotPlace[]>([]);
  const isLoading = ref(true);
  const error = ref<string | null>(null);
  const lastUpdated = ref<Date | null>(null);
  let interval: ReturnType<typeof setInterval> | null = null;

  const loadRanking = async () => {
    try {
      isLoading.value = true;
      error.value = null;
      console.log("[useHotPlacesRanking] Loading hot places ranking...");

      const data = await fetchHotPlacesRanking(limit);
      ranking.value = data;
      lastUpdated.value = new Date();

      console.log(
        "[useHotPlacesRanking] Ranking loaded successfully:",
        data.length,
        "places"
      );
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to load ranking";
      error.value = errorMessage;
      console.error("[useHotPlacesRanking] Error:", errorMessage);
    } finally {
      isLoading.value = false;
    }
  };

  onMounted(() => {
    loadRanking();

    interval = setInterval(() => {
      console.log("[useHotPlacesRanking] Auto-updating ranking...");
      loadRanking();
    }, getUpdateInterval());
  });

  onUnmounted(() => {
    if (interval) clearInterval(interval);
  });

  return {
    ranking,
    isLoading,
    error,
    lastUpdated,
    refresh: loadRanking,
  };
}

/**
 * 핫플레이스 통계를 가져오고 1시간마다 자동 업데이트하는 Composable
 */
export function useHotPlacesStats() {
  const stats = ref<HotPlacesStats | null>(null);
  const isLoading = ref(true);
  const error = ref<string | null>(null);
  const lastUpdated = ref<Date | null>(null);
  let interval: ReturnType<typeof setInterval> | null = null;

  const loadStats = async () => {
    try {
      isLoading.value = true;
      error.value = null;
      console.log("[useHotPlacesStats] Loading hot places stats...");

      const data = await fetchHotPlacesStats();
      stats.value = data;
      lastUpdated.value = new Date();

      console.log("[useHotPlacesStats] Stats loaded successfully:", data);
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to load stats";
      error.value = errorMessage;
      console.error("[useHotPlacesStats] Error:", errorMessage);
    } finally {
      isLoading.value = false;
    }
  };

  onMounted(() => {
    loadStats();

    interval = setInterval(() => {
      console.log("[useHotPlacesStats] Auto-updating stats...");
      loadStats();
    }, getUpdateInterval());
  });

  onUnmounted(() => {
    if (interval) clearInterval(interval);
  });

  return {
    stats,
    isLoading,
    error,
    lastUpdated,
    refresh: loadStats,
  };
}

/**
 * 마지막 업데이트 시간을 포맷팅하는 유틸리티
 */
export function formatLastUpdated(date: Date | null): string {
  if (!date) return "업데이트 대기 중";

  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(minutes / 60);

  if (minutes < 1) return "방금 전";
  if (minutes < 60) return `${minutes}분 전`;
  if (hours < 24) return `${hours}시간 전`;

  return date.toLocaleString("ko-KR", {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}
