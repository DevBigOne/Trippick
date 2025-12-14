<template>
  <div
    ref="mapContainer"
    class="w-full h-full rounded-lg shadow-inner bg-gray-100"
  ></div>
</template>

<script setup lang="ts">
import { onMounted, watch, toRaw, ref } from "vue";

// [Type Definition] Kakao Map 타입 정의 (간소화)
declare global {
  interface Window {
    kakao: any;
  }
}
// [Props]
const props = defineProps<{
  attractions: any[]; // 검색 결과 (Pin Marker)
  places?: any[]; // 내 일정 (Numbered Marker + Polyline)
  focusDayIndex?: number | null; // Focus Mode: 특정 Day만 보기 (null=전체)
}>();

// [State]
const mapContainer = ref<HTMLElement | null>(null);
// Day별 색상 팔레트 (Tailwind CSS)
const DAY_COLORS = [
  "#EF4444", // Red (Day 1)
  "#3B82F6", // Blue (Day 2)
  "#10B981", // Emerald (Day 3)
  "#F59E0B", // Amber (Day 4)
  "#8B5CF6", // Violet (Day 5)
  "#EC4899", // Pink (Day 6)
  "#06B6D4", // Cyan (Day 7)
  "#6366F1", // Indigo (Day 8)
  "#84CC16", // Lime (Day 9)
  "#14B8A6", // Teal (Day 10)
];

// [State] Map Objects
let map: any = null;
let planMarkers: any[] = [];
let searchMarkers: any[] = [];
let planPolylines: Map<number, any> = new Map(); // 경로 선 객체들 (Key: dayIndex)

// [Methods] 지도 초기화 및 마커 업데이트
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

const updatePlanMarkers = (places: any[]) => {
  // 기존 계획 마커 제거
  if (planMarkers.length > 0) {
    planMarkers.forEach((marker) => marker.setMap(null));
    planMarkers = [];
  }

  // 기존 경로 선 제거
  planPolylines.forEach((line) => line.setMap(null));
  planPolylines.clear();

  const bounds = new window.kakao.maps.LatLngBounds();

  // 중복 좌표 처리를 위한 맵 (Key: "lat,lng", Value: count)
  // 중복 좌표 처리를 위한 맵 (Key: "lat,lng", Value: count)
  const positionMap = new Map<string, number>();
  // Day별로 좌표를 그룹핑하기 위한 맵
  const placesByDay = new Map<number, any[]>();

  places.forEach((place, index) => {
    // 대한민국 범위 내의 좌표만 유효한 것으로 인정 (튀는 현상 방지)
    // 위도: 33~43, 경도: 124~132
    if (!isValidCoordinate(place)) return;

    // 중복 방문 시 좌표 미세 조정 (Offset)
    // 같은 장소를 여러 번 방문할 경우 마커가 겹치지 않도록 경도(Longitude)를 살짝 이동
    const key = `${place.latitude},${place.longitude}`;
    let count = positionMap.get(key) || 0;
    positionMap.set(key, count + 1);

    // 0.00005도 약 5~6m 정도 차이 (줌 레벨에 따라 적절한 겹침 효과)
    const offsetLng = place.longitude + count * 0.00005;
    const markerPosition = new window.kakao.maps.LatLng(
      place.latitude,
      offsetLng
    );

    // Day 분류를 위해 좌표 저장
    if (place.dayIndex !== undefined) {
      if (!placesByDay.has(place.dayIndex)) placesByDay.set(place.dayIndex, []);
      placesByDay.get(place.dayIndex)!.push(place);
      // 저장 시 offset이 적용된 좌표도 함께 저장해야 선이 끊기지 않음
      place.offsetPosition = markerPosition;
    } else {
      // dayIndex가 없는 경우 (예외)
      if (!placesByDay.has(0)) placesByDay.set(0, []);
      placesByDay.get(0)!.push(place);
      place.offsetPosition = markerPosition;
    }

    // 번호가 있는 스프라이트 마커 (파란색)
    const imageSrc =
      "https://t1.daumcdn.net/localimg/localimages/07/mapapidoc/marker_number_blue.png";
    const imageSize = new window.kakao.maps.Size(36, 37);
    const imgOptions = {
      spriteSize: new window.kakao.maps.Size(36, 691),
      spriteOrigin: new window.kakao.maps.Point(0, index * 46 + 10),
      offset: new window.kakao.maps.Point(13, 37),
    };
    const markerImage = new window.kakao.maps.MarkerImage(
      imageSrc,
      imageSize,
      imgOptions
    );

    const marker = new window.kakao.maps.Marker({
      position: markerPosition,
      image: markerImage,
      zIndex: 3, // 내 일정은 검색 결과(2)보다 위에 표시
    });

    // 마커에 dayIndex 정보 저장 (for Focus Mode)
    (marker as any).dayIndex =
      place.dayIndex !== undefined ? place.dayIndex : 0;

    marker.setMap(map);
    planMarkers.push(marker);
    bounds.extend(markerPosition);
  });

  // Day별로 경로 선 그리기
  placesByDay.forEach((dayPlaces, dayIndex) => {
    const linePath = dayPlaces.map((p: any) => p.offsetPosition);
    const color = DAY_COLORS[dayIndex % DAY_COLORS.length] || "#3B82F6";

    if (linePath.length > 1) {
      const polyline = new window.kakao.maps.Polyline({
        path: linePath, // 선을 구성하는 좌표 배열
        strokeWeight: 4, // 선의 두께 (조금 더 두껍게)
        strokeColor: color, // Day별 색상 적용
        strokeOpacity: 0.9, // 선의 불투명도
        strokeStyle: "solid", // 선의 스타일
      });
      polyline.setMap(map);
      planPolylines.set(dayIndex, polyline);
    }
  });

  // 계획 마커가 있다면 지도 범위를 조정
  if (places.length > 0) {
    map.setBounds(bounds);
  }

  // 가시성 업데이트 (Focus 모드 반영)
  updateVisibility();
};

const updateSearchMarkers = (attractions: any[]) => {
  // 기존 검색 마커 제거
  if (searchMarkers.length > 0) {
    searchMarkers.forEach((marker) => marker.setMap(null));
    searchMarkers = [];
  }

  const bounds = new window.kakao.maps.LatLngBounds();

  attractions.forEach((place) => {
    if (!isValidCoordinate(place)) return;

    const markerPosition = new window.kakao.maps.LatLng(
      place.latitude,
      place.longitude
    );

    // 기본 일반 마커
    const marker = new window.kakao.maps.Marker({
      position: markerPosition,
      zIndex: 2, // 검색 마커는 계획 마커 아래에 표시
    });

    marker.setMap(map);
    searchMarkers.push(marker);
    bounds.extend(markerPosition);
  });

  if (attractions.length > 0) {
    map.setBounds(bounds);
  }
};

// [Methods] 유효 좌표 검증
const isValidCoordinate = (place: any) => {
  if (
    !place.latitude ||
    !place.longitude ||
    place.latitude < 33 ||
    place.latitude > 43 ||
    place.longitude < 124 ||
    place.longitude > 132
  ) {
    return false;
  }
  return true;
};

// [Focus Mode] 가시성 업데이트 로직
const updateVisibility = () => {
  if (!map) return;

  const currentFocus = props.focusDayIndex;

  // 1. 마커 필터링
  planMarkers.forEach((marker: any) => {
    // null(전체)이거나 해당 Day와 일치하면 표시
    if (
      currentFocus === undefined ||
      currentFocus === null ||
      marker.dayIndex === currentFocus
    ) {
      marker.setMap(map);
    } else {
      marker.setMap(null);
    }
  });

  // 2. 경로(Polyline) 필터링
  planPolylines.forEach((line, dayIndex) => {
    if (
      currentFocus === undefined ||
      currentFocus === null ||
      dayIndex === currentFocus
    ) {
      line.setMap(map);
    } else {
      line.setMap(null);
    }
  });
};

// [Watchers]
// 1. attractions prop이 변경되면 검색 마커 다시 그리기
watch(
  () => props.attractions,
  (newVal) => {
    if (map && newVal) {
      updateSearchMarkers(toRaw(newVal)); // Search Results
    }
  },
  { deep: true }
);

// 2. places prop이 변경되면 계획 마커 및 경로 다시 그리기
watch(
  () => props.places,
  (newVal) => {
    if (map && newVal) {
      // 검색 결과 대신 내 일정 장소를 마커로 표시
      // toRaw를 사용하여 Vue Reactivity Proxy를 제거하고 순수 배열로 전달
      updatePlanMarkers(toRaw(newVal)); // Planner Schedule
    }
  },
  { deep: true }
);

// 3. focusDayIndex prop이 변경되면 가시성 업데이트
watch(
  () => props.focusDayIndex,
  () => {
    updateVisibility();
  }
);

// [Lifecycle]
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
