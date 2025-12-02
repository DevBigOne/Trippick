<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { TrendingUp, MapPin, Users } from "lucide-vue-next";
import type { HotPlace } from "../utils/api";

const props = withDefaults(
  defineProps<{
    hotPlaces?: HotPlace[];
    height?: string;
  }>(),
  {
    hotPlaces: () => [],
    height: "600px",
  }
);

const emit = defineEmits<{
  (e: "placeClick", place: HotPlace): void;
}>();

const mapRef = ref<HTMLDivElement | null>(null);
const map = ref<any>(null);
const markers = ref<any[]>([]);
const isLoaded = ref(false);
const apiError = ref(false);
const selectedPlace = ref<HotPlace | null>(null);

// Naver Maps API 로드
onMounted(() => {
  const clientId = "YOUR_NAVER_MAP_CLIENT_ID";

  // API 키가 기본값인 경우 에러 표시
  if (clientId === "YOUR_NAVER_MAP_CLIENT_ID") {
    apiError.value = true;
    return;
  }

  if ((window as any).naver && (window as any).naver.maps) {
    isLoaded.value = true;
    return;
  }

  // 이미 로딩 중인 스크립트가 있는지 확인
  const existingScript = document.querySelector(
    'script[src*="openapi.map.naver.com"]'
  );
  if (existingScript) {
    const checkNaverMaps = setInterval(() => {
      if ((window as any).naver && (window as any).naver.maps) {
        isLoaded.value = true;
        clearInterval(checkNaverMaps);
      }
    }, 100);

    setTimeout(() => {
      clearInterval(checkNaverMaps);
      if (!isLoaded.value) {
        apiError.value = true;
      }
    }, 10000);
    return;
  }

  const script = document.createElement("script");
  script.src = `https://openapi.map.naver.com/openapi/v3/maps.js?ncpClientId=${clientId}`;
  script.async = true;

  script.onload = () => {
    const checkNaverMaps = setInterval(() => {
      if ((window as any).naver && (window as any).naver.maps) {
        isLoaded.value = true;
        clearInterval(checkNaverMaps);
      }
    }, 100);

    setTimeout(() => {
      clearInterval(checkNaverMaps);
      if (!isLoaded.value) {
        apiError.value = true;
      }
    }, 5000);
  };

  script.onerror = () => {
    console.error("네이버 지도 API 로드 실패");
    apiError.value = true;
  };

  document.head.appendChild(script);
});

// 지도 초기화
watch(isLoaded, (loaded) => {
  if (!loaded || !mapRef.value || map.value) return;

  const naver = (window as any).naver;
  const mapOptions = {
    center: new naver.maps.LatLng(36.5, 127.5), // 한국 중심
    zoom: 7,
    zoomControl: true,
    zoomControlOptions: {
      position: naver.maps.Position.TOP_RIGHT,
    },
    mapTypeControl: true,
    mapTypeControlOptions: {
      position: naver.maps.Position.TOP_LEFT,
    },
  };

  const naverMap = new naver.maps.Map(mapRef.value, mapOptions);
  map.value = naverMap;
});

// 마커 업데이트
watch([() => props.hotPlaces, map, isLoaded], () => {
  if (!map.value || !isLoaded.value) return;

  const naver = (window as any).naver;

  // 기존 마커 제거
  markers.value.forEach((marker) => marker.setMap(null));

  // 새 마커 추가
  const newMarkers = props.hotPlaces.map((place) => {
    // 인기도에 따른 마커 크기 및 색상
    const popularity = Math.min(place.count / 10, 1); // 0~1 사이 값
    const size = 30 + popularity * 20; // 30~50px
    const hue = 270 - popularity * 90; // 270(보라) ~ 180(파랑)

    const marker = new naver.maps.Marker({
      position: new naver.maps.LatLng(place.lat, place.lng),
      map: map.value,
      title: place.name,
      icon: {
        content: `
          <div style="
            width: ${size}px;
            height: ${size}px;
            background: linear-gradient(135deg, hsl(${hue}, 70%, 60%), hsl(${
          hue + 30
        }, 80%, 50%));
            color: white;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: bold;
            font-size: ${12 + popularity * 4}px;
            border: 3px solid white;
            box-shadow: 0 4px 12px rgba(0,0,0,0.3);
            cursor: pointer;
            transition: transform 0.2s;
          " onmouseover="this.style.transform='scale(1.1)'" onmouseout="this.style.transform='scale(1)'">
            ${place.count}
          </div>
        `,
        size: new naver.maps.Size(size, size),
        anchor: new naver.maps.Point(size / 2, size / 2),
      },
    });

    // 정보창
    const infoWindow = new naver.maps.InfoWindow({
      content: `
        <div style="padding: 16px; min-width: 280px; max-width: 320px;">
          <div style="display: flex; align-items: start; gap: 12px; margin-bottom: 12px;">
            <div style="
              width: 48px;
              height: 48px;
              background: linear-gradient(135deg, hsl(${hue}, 70%, 60%), hsl(${
        hue + 30
      }, 80%, 50%));
              color: white;
              border-radius: 12px;
              display: flex;
              align-items: center;
              justify-content: center;
              font-weight: bold;
              font-size: 18px;
              flex-shrink: 0;
            ">
              ${place.count}
            </div>
            <div style="flex: 1; min-width: 0;">
              <h3 style="margin: 0 0 4px 0; font-size: 16px; font-weight: 600; color: #1a1a1a;">
                ${place.name}
              </h3>
              <p style="margin: 0; color: #666; font-size: 13px;">
                📍 ${place.location}
              </p>
            </div>
          </div>
          
          ${
            place.tags && place.tags.length > 0
              ? `
            <div style="margin-bottom: 12px; display: flex; flex-wrap: gap: 6px;">
              ${place.tags
                .map(
                  (tag) => `
                <span style="
                  padding: 4px 10px;
                  background: #f3f4f6;
                  color: #6b7280;
                  border-radius: 12px;
                  font-size: 12px;
                ">${tag}</span>
              `
                )
                .join("")}
            </div>
          `
              : ""
          }
          
          <div style="
            padding: 12px;
            background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
            border-radius: 8px;
            margin-bottom: 12px;
          ">
            <div style="display: flex; align-items: center; gap: 8px; color: #0369a1;">
              <span style="font-size: 20px;">👥</span>
              <span style="font-size: 14px; font-weight: 600;">
                ${place.count}개의 여행 계획에 포함
              </span>
            </div>
          </div>
          
          ${
            place.travelPlans && place.travelPlans.length > 0
              ? `
            <div style="margin-bottom: 12px;">
              <p style="font-size: 13px; font-weight: 600; color: #4b5563; margin: 0 0 8px 0;">
                📋 포함된 여행 계획
              </p>
              <div style="max-height: 80px; overflow-y: auto;">
                ${place.travelPlans
                  .slice(0, 3)
                  .map(
                    (plan) => `
                  <div style="
                    padding: 6px 0;
                    font-size: 13px;
                    color: #6b7280;
                    border-bottom: 1px solid #f3f4f6;
                  ">• ${plan}</div>
                `
                  )
                  .join("")}
                ${
                  place.travelPlans.length > 3
                    ? `
                  <div style="
                    padding: 6px 0;
                    font-size: 12px;
                    color: #9ca3af;
                  ">외 ${place.travelPlans.length - 3}개...</div>
                `
                    : ""
                }
              </div>
            </div>
          `
              : ""
          }
          
          <button id="view-place-btn-${place.lat}-${place.lng}" style="
            width: 100%;
            padding: 10px 16px;
            background: linear-gradient(to right, #3b82f6, #9333ea);
            color: white;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-size: 14px;
            font-weight: 600;
            transition: opacity 0.2s;
          " onmouseover="this.style.opacity='0.9'" onmouseout="this.style.opacity='1'">
            상세보기
          </button>
        </div>
      `,
      borderWidth: 0,
      backgroundColor: "transparent",
      disableAnchor: true,
      pixelOffset: new naver.maps.Point(0, -10),
    });

    // 마커 클릭 이벤트
    naver.maps.Event.addListener(marker, "click", () => {
      infoWindow.open(map.value, marker);
      selectedPlace.value = place;

      setTimeout(() => {
        const viewBtn = document.getElementById(
          `view-place-btn-${place.lat}-${place.lng}`
        );
        if (viewBtn) {
          viewBtn.onclick = () => {
            emit("placeClick", place);
            infoWindow.close();
          };
        }
      }, 100);
    });

    return marker;
  });

  markers.value = newMarkers;

  // 모든 마커가 보이도록 bounds 조정
  if (props.hotPlaces.length > 0) {
    const bounds = new naver.maps.LatLngBounds();
    props.hotPlaces.forEach((place) => {
      bounds.extend(new naver.maps.LatLng(place.lat, place.lng));
    });
    map.value.fitBounds(bounds);
  }
});
</script>

<template>
  <div
    v-if="!isLoaded && !apiError"
    class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-100"
  >
    <div class="p-6 border-b border-gray-100">
      <h3 class="flex items-center gap-2 text-lg font-semibold">
        <TrendingUp class="w-5 h-5 text-purple-600" />
        핫플레이스 지도
      </h3>
    </div>
    <div
      class="flex flex-col items-center justify-center gap-4"
      :style="{ height }"
    >
      <div
        class="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-600"
      ></div>
      <p class="text-gray-600">네이버 지도 로딩 중...</p>
    </div>
  </div>

  <div
    v-else-if="apiError"
    class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-100"
  >
    <div class="p-6 border-b border-gray-100">
      <h3 class="flex items-center gap-2 text-lg font-semibold">
        <TrendingUp class="w-5 h-5 text-purple-600" />
        핫플레이스 지도
      </h3>
    </div>
    <div
      class="flex flex-col items-center justify-center gap-4 p-8"
      :style="{ height }"
    >
      <div
        class="w-16 h-16 bg-amber-100 rounded-full flex items-center justify-center"
      >
        <MapPin class="w-8 h-8 text-amber-600" />
      </div>
      <div class="text-center max-w-md">
        <p class="text-amber-600 mb-2">네이버 지도 API 설정 필요</p>
        <p class="text-sm text-gray-600 bg-amber-50 p-4 rounded-lg">
          src/components/HotPlacesMap.vue 파일에서<br />
          네이버 지도 Client ID를 설정해주세요
        </p>
        <p class="text-xs text-gray-500 mt-3">
          📖 https://www.ncloud.com/product/applicationService/maps
        </p>
      </div>
    </div>
  </div>

  <div
    v-else
    class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-100"
  >
    <div
      class="p-6 border-b border-gray-100 bg-gradient-to-r from-purple-50 to-blue-50"
    >
      <div class="flex items-center justify-between">
        <h3 class="flex items-center gap-2 text-lg font-semibold">
          <TrendingUp class="w-5 h-5 text-purple-600" />
          핫플레이스 지도
        </h3>
        <div
          class="flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800"
        >
          <Users class="w-3 h-3" />
          {{ hotPlaces.length }}개 장소
        </div>
      </div>
      <p class="text-sm text-gray-600 mt-2">
        마커 크기가 클수록 더 많은 여행 계획에 포함된 인기 장소입니다
      </p>
    </div>
    <div class="p-0">
      <div ref="mapRef" :style="{ width: '100%', height }" />
    </div>

    <div
      v-if="selectedPlace"
      class="p-4 bg-gradient-to-r from-blue-50 to-purple-50 border-t border-gray-100"
    >
      <div class="flex items-center gap-3">
        <div
          class="w-12 h-12 bg-gradient-to-br from-blue-500 to-purple-600 text-white rounded-lg flex items-center justify-center shadow-sm"
        >
          <span class="font-bold">{{ selectedPlace.count }}</span>
        </div>
        <div class="flex-1">
          <h4 class="font-semibold text-gray-900">{{ selectedPlace.name }}</h4>
          <p class="text-sm text-gray-600">📍 {{ selectedPlace.location }}</p>
        </div>
      </div>
    </div>
  </div>
</template>
