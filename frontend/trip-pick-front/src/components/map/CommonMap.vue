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
// [Props] 프롭스 정의
const props = defineProps<{
  attractions: any[]; // 검색 결과 (Pin Marker)
  places?: any[]; // 내 일정 (Numbered Marker + Polyline)
  focusDayIndex?: number | null; // Focus Mode: 특정 Day만 보기 (null=전체)
}>();

// [Emits] 이벤트를 정의합니다.
const emit = defineEmits<{
  (e: 'map-click'): void;
}>();

// [State] 상태 변수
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

// [State] 지도 객체 및 마커 관리
let map: any = null;
let planMarkersMap = new Map<string, any>(); // Key: contentId, Value: Marker Object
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

  // [Event] 맵 배경 클릭 시 이벤트 (선택 해제용)
  window.kakao.maps.event.addListener(map, 'click', () => {
    // 오버레이가 열려있다면 닫기
    if (activeOverlay) {
      activeOverlay.setMap(null);
      activeOverlay = null;
    }
    // 부모 컴포넌트에 알림
    emit('map-click');
  });

  // [Fix] 초기 데이터가 잇는 경우 즉시 렌더링 (상세 페이지 등 Read-Only 모드 대응)
  if (props.places && props.places.length > 0) {
    updatePlanMarkers(toRaw(props.places));
  }
  if (props.attractions && props.attractions.length > 0) {
    updateSearchMarkers(toRaw(props.attractions), toRaw(props.places));
  }
};

const updatePlanMarkers = (places: any[]) => {
  // 새로운 데이터 집합 (IDs) 및 위치 정보 준비
  const newPlaceIds = new Set();
  const positionMap = new Map<string, number>(); // 중복 좌표 처리용
  const placesByDay = new Map<number, any[]>(); // Polyline용
  const bounds = new window.kakao.maps.LatLngBounds(); // 지도 범위 계산

  // 좌표 계산 및 데이터 전처리 (Offset Logic 포함)
  places.forEach((place) => {
    if (!isValidCoordinate(place)) return;

    const id = String(place.contentId || place.id);
    newPlaceIds.add(id);

    // 중복 좌표 계산 (Offset)
    const key = `${place.latitude},${place.longitude}`;
    let count = positionMap.get(key) || 0;
    positionMap.set(key, count + 1);

    const offsetLng = place.longitude + count * 0.00005;
    const finalLat = place.latitude;
    const finalLng = offsetLng;

    // 계산된 좌표를 place 객체에 임시 저장 (비교용)
    place._finalLat = finalLat;
    place._finalLng = finalLng;

    // Day 분류 (Polyline용)
    const dayIdx = place.dayIndex !== undefined ? place.dayIndex : 0;
    if (!placesByDay.has(dayIdx)) placesByDay.set(dayIdx, []);
    placesByDay.get(dayIdx)!.push({
      ...place,
      offsetPosition: new window.kakao.maps.LatLng(finalLat, finalLng),
    });
  });

  // [DELETE] 처리: 새 목록에 없는 기존 마커 제거
  for (const [id, marker] of planMarkersMap) {
    if (!newPlaceIds.has(id)) {
      marker.setMap(null);
      planMarkersMap.delete(id);
    }
  }

  // NEW] & [UPDATE] & [SKIP] 처리
  places.forEach((place, index) => {
    if (!isValidCoordinate(place)) return;

    const id = String(place.contentId || place.id);
    const existingMarker = planMarkersMap.get(id);
    const newPosition = new window.kakao.maps.LatLng(
      place._finalLat,
      place._finalLng
    );

    // Bounds 확장
    bounds.extend(newPosition);

    const dayIndex = place.dayIndex !== undefined ? place.dayIndex : 0;
    const color = DAY_COLORS[dayIndex % DAY_COLORS.length] || "#3B82F6";

    if (existingMarker) {
      // [UPDATE] or [SKIP]
      const oldPos = existingMarker.getPosition();
      const oldDayIndex = (existingMarker as any).dayIndex;
      const oldIndex = (existingMarker as any).orderIndex; // 마커 순서(비주얼)

      // 치가 바뀌었으면 이동
      // 미세 오차(float) 고려하여 비교
      const isMoved =
        Math.abs(oldPos.getLat() - place._finalLat) > 0.0000001 ||
        Math.abs(oldPos.getLng() - place._finalLng) > 0.0000001;

      if (isMoved) {
        existingMarker.setPosition(newPosition);
      }

      // Day(색상)나 순서(번호)가 바뀌었으면 DOM + DayIndex 업데이트
      if (oldDayIndex !== dayIndex || oldIndex !== index) {
        // 기존 DOM 엘리먼트를 재활용하거나 새로 생성하여 setContent
        // 편의상 새로 생성 (비용이 크지 않음)
        const newContent = createMarkerContent(
          place,
          index,
          color,
          newPosition
        );
        existingMarker.setContent(newContent);
        (existingMarker as any).dayIndex = dayIndex;
        (existingMarker as any).orderIndex = index;

        // 중요: 커스텀 오버레이는 position 변경 시 다시 그려야 할 수 있음 (Re-set map if needed)
        // Kakao API는 setContent/setPosition 시 자동 반영됨.
      } else {
        // [SKIP] 변경 없음 -> 아무것도 안 함 (최적화 핵심)
      }
    } else {
      // [NEW] 새 마커 생성
      const content = createMarkerContent(place, index, color, newPosition);

      const customMarker = new window.kakao.maps.CustomOverlay({
        position: newPosition,
        content: content,
        map: map,
        yAnchor: 1,
      });

      (customMarker as any).dayIndex = dayIndex;
      (customMarker as any).orderIndex = index;
      (customMarker as any).contentId = id;
      (customMarker as any).placeData = place;

      planMarkersMap.set(id, customMarker);
    }
  });

  // 경로(Polyline) 업데이트
  planPolylines.forEach((line) => line.setMap(null));
  planPolylines.clear();

  placesByDay.forEach((dayPlaces, dayIndex) => {
    const linePath = dayPlaces.map((p: any) => p.offsetPosition);
    const color = DAY_COLORS[dayIndex % DAY_COLORS.length] || "#3B82F6";

    if (linePath.length > 1) {
      const polyline = new window.kakao.maps.Polyline({
        path: linePath,
        strokeWeight: 4,
        strokeColor: color,
        strokeOpacity: 0.9,
        strokeStyle: "solid",
      });
      polyline.setMap(map);
      planPolylines.set(dayIndex, polyline);
    }
  });

  // 가시성 및 범위 업데이트
  if (places.length > 0) {
    if (!bounds.isEmpty()) {
      // 20px 패딩을 주어 마커가 가장자리에 붙지 않도록 최적화 (여백 최소화)
      map.setBounds(bounds, 20, 20, 20, 20);
    }
  }
  updateVisibility();
};

// [Helper] 마커 DOM 생성 함수 (플래너 일정용: 번호 포함)
const createMarkerContent = (
  place: any,
  index: number,
  color: string,
  position: any
) => {
  const container = document.createElement("div");
  container.className = "relative flex flex-col items-center group cursor-pointer transition-transform duration-300 hover:-translate-y-1 hover:scale-110 z-30";

  container.addEventListener("click", () => {
    openOverlay(place, { getPosition: () => position });
  });

  // Pin Head (Circle with Number)
  const pinHead = document.createElement("div");
  pinHead.className = "w-9 h-9 rounded-full shadow-2xl flex items-center justify-center font-black text-white text-[13px] relative z-20 border-[3px] border-white ring-1 ring-black/5";
  pinHead.style.backgroundColor = color;
  pinHead.innerText = String(index + 1);
  container.appendChild(pinHead);

  // Pin Tail (Triangle)
  const pinTail = document.createElement("div");
  pinTail.className = "absolute -bottom-1 w-3 h-3 rotate-45 z-10 shadow-lg";
  pinTail.style.backgroundColor = color;
  container.appendChild(pinTail);

  return container;
};

// [Helper] 검색 마커 DOM 생성 함수 (순위에 따른 차별화된 디자인)
const createSearchMarkerContent = (place: any, position: any) => {
  const container = document.createElement("div");
  container.className = "relative flex flex-col items-center group cursor-pointer transition-all duration-300 hover:-translate-y-2 z-20";

  container.addEventListener("click", () => {
    openOverlay(place, { getPosition: () => position });
  });

  const rank = place.rank;
  const isTopRank = rank && rank <= 3;

  if (isTopRank) {
    // 1, 2, 3등: 적절한 크기의 핀(못) 모양 마커
    const pin = document.createElement("div");
    pin.className = "relative w-8 h-8 rounded-full flex items-center justify-center font-black text-white text-xs z-20 border-2 border-white shadow-lg transition-transform group-hover:scale-110";
    
    // 순위별 금, 은, 동 색상
    if (rank === 1) pin.className += " bg-amber-400 text-amber-950";
    else if (rank === 2) pin.className += " bg-slate-300 text-slate-900";
    else if (rank === 3) pin.className += " bg-orange-500 text-white";
    
    pin.innerText = String(rank);
    container.appendChild(pin);

    // 뾰족한 꼬리
    const tail = document.createElement("div");
    tail.className = "absolute -bottom-1 w-2.5 h-2.5 rotate-45 z-10 shadow-sm border-r border-b border-white/30";
    if (rank === 1) tail.className += " bg-amber-400";
    else if (rank === 2) tail.className += " bg-slate-300";
    else tail.className += " bg-orange-500";
    container.appendChild(tail);
  } else {
    // 나머지: 선명하고 세련된 인디고 핀 (지도와 확실히 대비됨)
    const pin = document.createElement("div");
    pin.className = "w-5 h-5 bg-indigo-600 rounded-full border-[2.5px] border-white shadow-[0_4px_12px_rgba(79,70,229,0.4)] ring-1 ring-black/5 transition-all group-hover:bg-blue-400 group-hover:scale-125 flex items-center justify-center relative z-20";
    
    // 내부 작은 흰색 점
    const inner = document.createElement("div");
    inner.className = "w-1.5 h-1.5 bg-white rounded-full opacity-80 shadow-inner";
    pin.appendChild(inner);
    container.appendChild(pin);

    // 꼬리
    const tail = document.createElement("div");
    tail.className = "absolute -bottom-0.5 w-2 h-2 rotate-45 bg-indigo-600 z-10 border-r border-b border-white/20 transition-colors group-hover:bg-blue-400";
    container.appendChild(tail);

    // Glow Animation
    const glow = document.createElement("div");
    glow.className = "absolute w-8 h-8 bg-indigo-400/30 rounded-full animate-ping opacity-0 group-hover:opacity-100";
    container.appendChild(glow);
  }

  return container;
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
      const searchId =
        place.no || place.contentid || place.contentId || place.id;

      if (!planId || !searchId) return false;

      // 문자열로 변환하여 비교 (Type Mismatch 방지)
      // ID 비교 (우선순위)
      const idMatch = String(planId) === String(searchId);
      if (idMatch) return true;

      // 좌표 비교 (Fallback: ID가 다를 경우 위치로 판단)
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

    const rank = place.rank;
    const isTopRank = rank && rank <= 3;
    const content = createSearchMarkerContent(place, markerPosition);

    // zIndex 계산: 순위가 높을수록(작을수록) 더 큰 zIndex 부여
    let zIndex = 10;
    if (isTopRank) {
      zIndex = 60 - rank; // 1등: 59, 2등: 58, 3등: 57
    }

    const marker = new window.kakao.maps.CustomOverlay({
      position: markerPosition,
      content: content,
      map: map,
      yAnchor: 0.5,
      zIndex: zIndex
    });

    // 마커에 ID 저장 (외부 제어용)
    const markerId = place.no || place.contentId || place.contentid || place.id;
    (marker as any).contentId = String(markerId);
    (marker as any).placeData = place; // 데이터 저장

    searchMarkers.push(marker);
    bounds.extend(markerPosition);
  });

  if (attractions.length > 0) {
    if (map) map.setBounds(bounds);
  }
};

// [Methods] 커스텀 오버레이 열기
const openOverlay = (place: any, marker: any) => {
  // 기존 오버레이 닫기
  if (activeOverlay) {
    activeOverlay.setMap(null);
  }

  // 오버레이 컨텐츠 생성 (HTML Element)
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

  // 오버레이 생성 및 표시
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

  // 마커 필터링
  planMarkersMap.forEach((marker: any) => {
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

  // 경로(Polyline) 필터링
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

// [Watchers] 감시자 정의
// attractions prop이 변경되면 검색 마커 다시 그리기
watch(
  () => props.attractions,
  (newVal) => {
    if (map && newVal) {
      updateSearchMarkers(toRaw(newVal)); // Search Results
    }
  },
  { deep: true }
);

// places prop이 변경되면 계획 마커 및 경로 다시 그리기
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

// focusDayIndex prop이 변경되면 가시성 업데이트
watch(
  () => props.focusDayIndex,
  () => {
    updateVisibility();
  }
);

// [Lifecycle] 라이프사이클 훅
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

// [Expose] 외부 노출 메서드
const selectMarker = (contentId: string) => {
  const idStr = String(contentId);
  
  // 1. 검색 결과(핫플레이스) 마커에서 찾기
  let targetMarker = searchMarkers.find(
    (m: any) => m.contentId === idStr
  );

  // 2. 만약 없으면 플랜 마커에서 찾기
  if (!targetMarker) {
    targetMarker = Array.from(planMarkersMap.values()).find(
      (m: any) => String(m.contentId) === idStr
    );
  }

  if (targetMarker) {
    // 줌 레벨 조정
    map.setLevel(3, { animate: true });

    // 지도를 해당 마커 위치로 부드럽게 이동
    map.panTo(targetMarker.getPosition());

    // 마커 강조 효과 (커스텀 오버레이의 경우 DOM 제어)
    const content = targetMarker.getContent();
    if (content instanceof HTMLElement) {
      // 기존에 강조된 마커가 있다면 원복 로직이 필요할 수 있으나, 
      // 간단히 현재 마커를 scale-125 처리
      content.classList.add('scale-125', 'z-50');
      // 일정 시간 후 원복하거나 선택 유지 (여기서는 선택 유지)
    }

    // 상세 정보 오버레이 열기 (해당 장소 데이터를 찾아야 함)
    // selectMarker 호출 시 데이터를 같이 넘겨받거나, 마커에 저장된 데이터를 활용
    const placeData = (targetMarker as any).placeData;
    if (placeData) {
      openOverlay(placeData, targetMarker);
    }
  }
};

const resetView = () => {
  if (map) {
    // 초기화: 서울 시청, 레벨 7 (initMap 설정값 참조)
    const defaultCenter = new window.kakao.maps.LatLng(37.566826, 126.9786567);
    map.setLevel(7, { animate: true });
    map.panTo(defaultCenter);

    // 오버레이 닫기
    if (activeOverlay) {
      activeOverlay.setMap(null);
      activeOverlay = null;
    }
  }
};

defineExpose({
  selectMarker,
  resetView
});
</script>

<style scoped>
/* No specific styles needed as Tailwind classes are used */
</style>
