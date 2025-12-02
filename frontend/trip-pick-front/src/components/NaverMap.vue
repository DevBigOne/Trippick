<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { Search, MapPin } from "lucide-vue-next";

interface MapLocation {
  lat: number;
  lng: number;
  name: string;
  address: string;
}

const props = withDefaults(
  defineProps<{
    locations?: MapLocation[];
    center?: { lat: number; lng: number };
    zoom?: number;
    height?: string;
    showSearch?: boolean;
  }>(),
  {
    locations: () => [],
    center: () => ({ lat: 37.5665, lng: 126.978 }),
    zoom: 12,
    height: "500px",
    showSearch: true,
  }
);

const emit = defineEmits<{
  (e: "locationSelect", location: MapLocation): void;
}>();

const mapRef = ref<HTMLDivElement | null>(null);
const map = ref<any>(null);
const markers = ref<any[]>([]);
const searchQuery = ref("");
const isLoaded = ref(false);
const apiError = ref(false);

// Naver Maps API 로드
onMounted(() => {
  const clientId = "YOUR_NAVER_MAP_CLIENT_ID";

  if (clientId === "YOUR_NAVER_MAP_CLIENT_ID") {
    apiError.value = true;
    return;
  }

  if ((window as any).naver && (window as any).naver.maps) {
    isLoaded.value = true;
    return;
  }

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
  script.src = `https://openapi.map.naver.com/openapi/v3/maps.js?ncpClientId=${clientId}&submodules=geocoder`;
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
    center: new naver.maps.LatLng(props.center.lat, props.center.lng),
    zoom: props.zoom,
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

// 장소 검색
const handleSearch = () => {
  if (!searchQuery.value.trim() || !map.value) return;

  const naver = (window as any).naver;
  if (naver && naver.maps && naver.maps.Service) {
    naver.maps.Service.geocode(
      {
        query: searchQuery.value,
      },
      (status: any, response: any) => {
        if (status !== naver.maps.Service.Status.OK) {
          alert("검색 결과가 없습니다.");
          return;
        }

        const result = response.v2.addresses[0];
        if (result) {
          const location: MapLocation = {
            lat: parseFloat(result.y),
            lng: parseFloat(result.x),
            name: searchQuery.value,
            address: result.roadAddress || result.jibunAddress,
          };

          map.value.setCenter(
            new naver.maps.LatLng(location.lat, location.lng)
          );
          map.value.setZoom(15);

          const marker = new naver.maps.Marker({
            position: new naver.maps.LatLng(location.lat, location.lng),
            map: map.value,
            title: location.name,
            animation: naver.maps.Animation.DROP,
          });

          const infoWindow = new naver.maps.InfoWindow({
            content: `
            <div style="padding: 12px; max-width: 250px;">
              <h3 style="margin: 0 0 8px 0; font-size: 16px; font-weight: 600;">${location.name}</h3>
              <p style="margin: 0 0 8px 0; color: #666; font-size: 14px;">${location.address}</p>
              <button id="select-location-btn" style="padding: 6px 16px; background: linear-gradient(to right, #3b82f6, #9333ea); color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 14px;">선택하기</button>
            </div>
          `,
          });

          naver.maps.Event.addListener(marker, "click", () => {
            infoWindow.open(map.value, marker);

            setTimeout(() => {
              const selectBtn = document.getElementById("select-location-btn");
              if (selectBtn) {
                selectBtn.onclick = () => {
                  emit("locationSelect", location);
                  infoWindow.close();
                  marker.setMap(null); // 검색 마커 제거
                };
              }
            }, 100);
          });

          infoWindow.open(map.value, marker);
        }
      }
    );
  }
};

// 마커 및 경로 업데이트
watch([() => props.locations, map, isLoaded], () => {
  if (!map.value || !isLoaded.value) return;

  const naver = (window as any).naver;

  // 기존 마커 제거
  markers.value.forEach((marker) => marker.setMap(null));

  // 새 마커 추가
  const newMarkers = props.locations.map((location, index) => {
    const marker = new naver.maps.Marker({
      position: new naver.maps.LatLng(location.lat, location.lng),
      map: map.value,
      title: location.name,
      icon: {
        content: `
          <div style="
            width: 32px;
            height: 32px;
            background: linear-gradient(to right, #3b82f6, #9333ea);
            color: white;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: bold;
            font-size: 14px;
            border: 3px solid white;
            box-shadow: 0 2px 6px rgba(0,0,0,0.3);
          ">
            ${index + 1}
          </div>
        `,
        size: new naver.maps.Size(32, 32),
        anchor: new naver.maps.Point(16, 16),
      },
    });

    const infoWindow = new naver.maps.InfoWindow({
      content: `
        <div style="padding: 12px; max-width: 250px;">
          <h3 style="margin: 0 0 4px 0; font-size: 16px; font-weight: 600;">${
            index + 1
          }. ${location.name}</h3>
          <p style="margin: 0; color: #666; font-size: 14px;">${
            location.address
          }</p>
        </div>
      `,
    });

    naver.maps.Event.addListener(marker, "click", () => {
      infoWindow.open(map.value, marker);
    });

    return marker;
  });

  markers.value = newMarkers;

  // 경로 그리기 (2개 이상의 장소가 있을 때)
  if (props.locations.length > 1) {
    const path = props.locations.map(
      (loc) => new naver.maps.LatLng(loc.lat, loc.lng)
    );

    new naver.maps.Polyline({
      map: map.value,
      path: path,
      strokeColor: "#8B5CF6",
      strokeOpacity: 0.8,
      strokeWeight: 3,
    });

    const bounds = new naver.maps.LatLngBounds();
    props.locations.forEach((loc) => {
      bounds.extend(new naver.maps.LatLng(loc.lat, loc.lng));
    });
    map.value.fitBounds(bounds);
  } else if (props.locations.length === 1) {
    map.value.setCenter(
      new naver.maps.LatLng(props.locations![0]!.lat, props.locations![0]!.lng)
    );
    map.value.setZoom(15);
  }
});
</script>

<template>
  <div
    v-if="!isLoaded && !apiError"
    class="bg-white rounded-lg border-2 border-dashed border-gray-200 p-8"
  >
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
    class="bg-red-50 rounded-lg border-2 border-red-200 p-8"
  >
    <div
      class="flex flex-col items-center justify-center gap-4"
      :style="{ height }"
    >
      <div
        class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center"
      >
        <MapPin class="w-8 h-8 text-red-500" />
      </div>
      <div class="text-center max-w-md">
        <p class="text-red-600 mb-2">네이버 지도 API 로드 실패</p>
        <p class="text-sm text-red-500 bg-white p-4 rounded-lg shadow-sm">
          유효한 네이버 지도 Client ID가 필요합니다
        </p>
      </div>
    </div>
  </div>

  <div
    v-else
    class="bg-white rounded-lg shadow-sm overflow-hidden border border-gray-200"
  >
    <div v-if="showSearch" class="p-4 border-b bg-gray-50">
      <div class="flex gap-2">
        <div class="relative flex-1">
          <Search
            class="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400"
          />
          <input
            type="text"
            placeholder="장소를 검색하세요 (예: 경복궁, 남산타워, 해운대)"
            class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
            v-model="searchQuery"
            @keypress.enter="handleSearch"
          />
        </div>
        <button
          @click="handleSearch"
          class="px-4 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700 transition-all"
        >
          검색
        </button>
      </div>
      <p class="text-xs text-gray-500 mt-2 flex items-center">
        <MapPin class="w-3 h-3 mr-1" />
        장소를 검색하고 마커를 클릭하여 여행 계획에 추가할 수 있습니다
      </p>
    </div>
    <div ref="mapRef" :style="{ width: '100%', height }" />
  </div>
</template>
