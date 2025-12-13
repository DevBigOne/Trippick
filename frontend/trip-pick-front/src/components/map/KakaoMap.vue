<template>
  <div
    ref="mapContainer"
    class="w-full h-full rounded-lg shadow-inner bg-gray-100"
  ></div>
</template>

<script setup lang="ts">
import { onMounted, watch, toRaw, ref } from "vue";

// Kakao Map 타입 정의 (간소화)
declare global {
  interface Window {
    kakao: any;
  }
}

const props = defineProps<{
  attractions: any[];
  places?: any[];
}>();

const mapContainer = ref<HTMLElement | null>(null);
let map: any = null;
let markers: any[] = [];

const initMap = () => {
  if (!mapContainer.value) {
    return;
  }

  const options = {
    center: new window.kakao.maps.LatLng(37.566826, 126.9786567), // 서울 시청
    level: 7,
  };

  map = new window.kakao.maps.Map(mapContainer.value, options);
};

const displayMarkers = (places: any[]) => {
  // 기존 마커 제거
  if (markers.length > 0) {
    markers.forEach((marker) => marker.setMap(null));
    markers = [];
  }

  const bounds = new window.kakao.maps.LatLngBounds();

  places.forEach((place) => {
    // [Changed] 대한민국 범위 내의 좌표만 유효한 것으로 인정 (튀는 현상 방지)
    // 위도(lat): 33~43, 경도(lng): 124~132
    if (
      !place.latitude ||
      !place.longitude ||
      place.latitude < 33 ||
      place.latitude > 43 ||
      place.longitude < 124 ||
      place.longitude > 132
    ) {
      console.warn(
        "Invalid coordinates filtered (Out of Korea):",
        place.title,
        place.latitude,
        place.longitude
      );
      return;
    }

    const markerPosition = new window.kakao.maps.LatLng(
      place.latitude,
      place.longitude
    );
    const marker = new window.kakao.maps.Marker({
      position: markerPosition,
    });

    marker.setMap(map);
    markers.push(marker);
    bounds.extend(markerPosition);

    // 마커 클릭 이벤트 (인포윈도우 등) 추가 가능
    window.kakao.maps.event.addListener(marker, "click", () => {
      // TODO: Emit event to parent to show details or add to plan
      console.log("Marker clicked:", place);
    });
  });

  if (places.length > 0) {
    map.setBounds(bounds);
  }
};

// attractions prop이 변경되면 마커 다시 그리기
watch(
  () => props.attractions,
  (newVal) => {
    if (map && newVal) {
      displayMarkers(toRaw(newVal));
    }
  },
  { deep: true }
);

// places prop이 변경되면 마커 다시 그리기
watch(
  () => props.places,
  (newVal) => {
    if (map && newVal) {
      // 검색 결과 대신 내 일정 장소를 마커로 표시
      // toRaw()를 사용하여 Vue Reactivity Proxy를 제거하고 순수 배열로 전달
      displayMarkers(toRaw(newVal));
    }
  },
  { deep: true }
);

onMounted(() => {
  const apiKey = import.meta.env.VITE_KAKAO_MAP_API_KEY;

  if (window.kakao && window.kakao.maps) {
    initMap();
  } else {
    const script = document.createElement("script");
    /* global kakao */
    script.onload = () => {
      window.kakao.maps.load(initMap);
    };
    script.src = `https://dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=${apiKey}`;
    document.head.appendChild(script);
  }
});
</script>

<style scoped>
/* No specific styles needed as Tailwind classes are used */
</style>
