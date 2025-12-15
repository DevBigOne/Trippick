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

let activeOverlay: any = null; // 현재 열려있는 커스텀 오버레이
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

  // [Fix] 초기 데이터가 잇는 경우 즉시 렌더링 (상세 페이지 등 Read-Only 모드 대응)
  if (props.places && props.places.length > 0) {
    updatePlanMarkers(toRaw(props.places));
  }
  if (props.attractions && props.attractions.length > 0) {
    updateSearchMarkers(toRaw(props.attractions), toRaw(props.places));
  }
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

    // CSS 커스텀 오버레이 마커 (핀 모양)
    const color = DAY_COLORS[place.dayIndex % DAY_COLORS.length] || "#3B82F6";
    const content = document.createElement("div");
    content.className = "relative group cursor-pointer hover:scale-110 transition-transform duration-200 z-10";

    // 마커 클릭 이벤트 (Card Overlay 열기)
    content.addEventListener("click", () => {
      openOverlay(place, { getPosition: () => markerPosition }); // CustomOverlay는 marker 객체가 아니므로 getPosition 메서드를 가진 객체 전달
    });

    // 핀 헤드 (원형 + 숫자)
    const pinHead = document.createElement("div");
    pinHead.className = "w-8 h-8 rounded-full shadow-lg flex items-center justify-center font-bold text-white text-sm relative z-20 border-2 border-white";
    pinHead.style.backgroundColor = color;
    pinHead.innerText = String(index + 1);
    content.appendChild(pinHead);

    // 핀 꼬리 (역삼각형)
    const pinTail = document.createElement("div");
    pinTail.className = "absolute -bottom-1.5 left-1/2 -translate-x-1/2 w-3 h-3 rotate-45 z-10";
    pinTail.style.backgroundColor = color;
    content.appendChild(pinTail);

    // 오버레이 생성
    const customMarker = new window.kakao.maps.CustomOverlay({
      position: markerPosition,
      content: content,
      map: map,
      yAnchor: 1, // 하단 중심이 좌표에 오도록 설정
    });

    // 마커에 dayIndex 정보 저장 (for Focus Mode)
    (customMarker as any).dayIndex =
      place.dayIndex !== undefined ? place.dayIndex : 0;

    // CustomOverlay는 setMap(map)으로 표시
    // planMarkers 배열에 저장하여 관리
    planMarkers.push(customMarker);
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
    // 모든 마커가 보이도록 지도 범위 재설정 (Auto Focus)
    map.setBounds(bounds);
  }

  // 가시성 업데이트 (Focus 모드 반영)
  updateVisibility();
};

const updateSearchMarkers = (attractions: any[], latestPlaces?: any[]) => {
  // 기존 검색 마커 제거
  if (searchMarkers.length > 0) {
    searchMarkers.forEach((marker) => marker.setMap(null));
    searchMarkers = [];
  }

  const bounds = new window.kakao.maps.LatLngBounds();

  // 최신 places 목록 사용 (인자로 전달받은 경우 우선 사용, 아니면 props 사용)
  const currentPlaces = latestPlaces || props.places;

  attractions.forEach((place) => {
    if (!isValidCoordinate(place)) return;

    // 이미 일정에 추가된 장소라면 검색 마커 생성 건너뛰기
    const isAlreadyInPlan = currentPlaces?.some((planPlace: any) => {
      // Plan ID: contentId가 우선, 없으면 id 사용
      const planId = planPlace.contentId || planPlace.id;
      // Search result ID: no, contentid, contentId, id 순서로 확인
      const searchId = place.no || place.contentid || place.contentId || place.id;

      if (!planId || !searchId) return false;

      // 문자열로 변환하여 비교 (Type Mismatch 방지)
      // 1. ID 비교 (우선순위)
      const idMatch = String(planId) === String(searchId);
      if (idMatch) return true;

      // 2. 좌표 비교 (Fallback: ID가 다를 경우 위치로 판단)
      // 소수점 오차를 무시하기 위해 일정 수준 이하의 차이는 같은 장소로 간주
      const latDiff = Math.abs(planPlace.latitude - place.latitude);
      const lngDiff = Math.abs(planPlace.longitude - place.longitude);
      // 0.00005도 ≈ 5~6m (이 정도 거리 내에 있으면 같은 장소로 간주)
      return latDiff < 0.00005 && lngDiff < 0.00005;
    });

    if (isAlreadyInPlan) return;





    const markerPosition = new window.kakao.maps.LatLng(
      place.latitude,
      place.longitude
    );

    const marker = new window.kakao.maps.Marker({
      position: markerPosition,
      zIndex: 2, // 검색 마커는 계획 마커 아래에 표시
    });

    // 마커에 ID 저장 (외부 제어용)
    const markerId = place.no || place.contentId || place.contentid || place.id;
    (marker as any).contentId = String(markerId);

    // 마커 클릭 시 커스텀 오버레이 표시
    window.kakao.maps.event.addListener(marker, "click", () => {
      openOverlay(place, marker);
    });

    marker.setMap(map);
    searchMarkers.push(marker);
    bounds.extend(markerPosition);
  });

  if (attractions.length > 0) {
    map.setBounds(bounds);
  }
};

// [Methods] 커스텀 오버레이 열기
const openOverlay = (place: any, marker: any) => {
  // 1. 기존 오버레이 닫기
  if (activeOverlay) {
    activeOverlay.setMap(null);
  }

  // 2. 오버레이 컨텐츠 생성 (HTML Element)
  const content = document.createElement("div");
  content.className =
    "relative bg-white rounded-xl shadow-xl border border-gray-200 w-64 p-3 z-50 animate-fade-in-up transform transition-all duration-200 ease-out";

  // 닫기 버튼
  const closeBtn = document.createElement("button");
  closeBtn.className =
    "absolute top-2 right-2 text-gray-400 hover:text-gray-600 focus:outline-none";
  closeBtn.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>`;
  closeBtn.onclick = () => {
    overlay.setMap(null);
    activeOverlay = null;
  };
  content.appendChild(closeBtn);

  // 내용 컨테이너
  const infoContainer = document.createElement("div");
  infoContainer.className = "flex gap-3 items-start mt-1";

  // 이미지 (검색결과: firstImage, 내일정: imageUrl, 없으면 기본값)
  const imgUrl = place.firstImage || place.imageUrl;
  if (imgUrl) {
    const img = document.createElement("img");
    img.className = "w-12 h-12 rounded-lg object-cover bg-gray-100 shrink-0";
    img.src = imgUrl;
    infoContainer.appendChild(img);
  } else {
    // 이미지가 없을 경우 아이콘 표시 (옵션)
    const noImg = document.createElement("div");
    noImg.className =
      "w-12 h-12 rounded-lg bg-gray-100 flex items-center justify-center text-gray-400 text-xs shrink-0";
    noImg.innerText = "No Img";
    infoContainer.appendChild(noImg);
  }

  // 텍스트 정보
  const textDiv = document.createElement("div");
  textDiv.className = "flex-1 min-w-0";

  // 타입/태그 (있으면)
  const typeName =
    place.contentTypeId === 12
      ? "관광지"
      : place.contentTypeId === 39
      ? "음식점"
      : place.contentTypeId === 32
      ? "숙박"
      : "장소";
  const typeBadge = document.createElement("div");
  typeBadge.className = "text-xs font-bold text-blue-500 mb-0.5";
  typeBadge.innerText = typeName;
  textDiv.appendChild(typeBadge);

  // 제목
  const titleDiv = document.createElement("div");
  titleDiv.className =
    "font-bold text-gray-800 text-sm truncate leading-tight mb-1";
  titleDiv.innerText = place.title || place.name;
  textDiv.appendChild(titleDiv);

  // 주소
  const addrDiv = document.createElement("div");
  addrDiv.className = "text-xs text-gray-500 truncate";
  addrDiv.innerText = place.addr1 || place.address || "";
  textDiv.appendChild(addrDiv);

  infoContainer.appendChild(textDiv);
  content.appendChild(infoContainer);

  // 말풍선 꼬리
  const tail = document.createElement("div");
  tail.className =
    "absolute -bottom-1.5 left-1/2 -translate-x-1/2 w-3 h-3 bg-white rotate-45 border-b border-r border-gray-200";
  content.appendChild(tail);

  // 3. 오버레이 생성 및 표시
  const overlay = new window.kakao.maps.CustomOverlay({
    content: content,
    map: map,
    position: marker.getPosition(),
    yAnchor: 1.15, // 마커 바로 위 (조정값)
    zIndex: 10,
  });

  activeOverlay = overlay;

  // 지도 중심 이동 (선택 사항: 클릭 시 해당 위치로 부드럽게 이동)
  map.panTo(marker.getPosition());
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
      const rawPlaces = toRaw(newVal);
      updatePlanMarkers(rawPlaces); // Planner Schedule

      // 일정 변경 시 검색 마커도 업데이트 (중복 숨김 처리 반영)
      // 주의: attractions가 변경되지 않았더라도 duplicate 로직을 다시 태워야 하므로 재호출 필요
      // 핵심 수정: 방금 업데이트된 따끈따끈한 rawPlaces를 직접 넘겨줌 (Reactivity Timing 해결)
      if (props.attractions) {
        updateSearchMarkers(toRaw(props.attractions), rawPlaces);
      }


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


// [Expose] 부모 컴포넌트에서 호출 가능한 메서드 (목록 클릭 시 연동)
const selectMarker = (contentId: string) => {
  const targetMarker = searchMarkers.find(
    (m: any) => m.contentId === String(contentId)
  );

  if (targetMarker) {
    // 해당 마커의 클릭 이벤트 트리거 (오버레이 열기)
    window.kakao.maps.event.trigger(targetMarker, "click");
    // 지도를 해당 마커 위치로 부드럽게 이동
    map.panTo(targetMarker.getPosition());
  }
};

defineExpose({
  selectMarker,
});
</script>

<style scoped>
/* No specific styles needed as Tailwind classes are used */
</style>
