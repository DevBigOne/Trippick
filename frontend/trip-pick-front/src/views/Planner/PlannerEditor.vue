<script setup lang="ts">
// --- Imports ------------------------------------------
import { ref, computed, onMounted, onUnmounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Plus,
  Trash2,
  Calendar,
  Image as ImageIcon,
  Upload,
  Menu,
  ChevronLeft,
  ChevronDown,
  ChevronUp,
  List,
  ArrowUp,
  ArrowDown,
  MapPin,
  Eye,
  EyeOff,
  Save,
  Zap,
  UserPlus,
  Users,
} from "lucide-vue-next";
import {
  createTravelPlan,
  updateTravelPlan,
  getTravelPlanDetail,
  getPlanMembers,
} from "../../api/planner";
import CommonMap from "../../components/map/CommonMap.vue";
import AttractionSearchForm from "../../components/map/AttractionSearchForm.vue";
import PlaceBlock from "../../components/PlaceBlock.vue";
import PlaceDetailModal from "../../components/planner/PlaceDetailModal.vue";
import InviteMemberModal from "../../components/planner/InviteMemberModal.vue";
import TagSelector from "../../components/TagSelector.vue";
import VueDraggable from "vuedraggable";
import type { Place, TravelPlan } from "../../types/planner";
import { useNotificationStore } from "@/stores/notification";
import ConfirmModal from "@/components/ConfirmModal.vue";
import {
  listAttractions,
  listSidos,
  listContentTypes,
} from "../../api/attraction";
import { uploadImage } from "../../api/file";
import SockJS from "sockjs-client";
import Stomp from "stompjs";
import { useUserStore } from "@/stores/user";

// --- Refs ---------------------------------------------
const mapRef = ref<InstanceType<typeof CommonMap> | null>(null);
let stompClient: any = null;
const isSyncing = ref(false);
const mySessionId = Math.random().toString(36).substring(2, 15);

// --- Route Setup --------------------------------------
const route = useRoute();
const router = useRouter();
const planId = route.params.id as string;
const isNew = planId === "new";

// --- User Store ---------------------------------------
// --- User Store ---------------------------------------
const userStore = useUserStore();
import { usePlannerStore } from "@/stores/planner";
const plannerStore = usePlannerStore();
const notificationStore = useNotificationStore();

// Confirm Modal State
const confirmState = ref({
  isOpen: false,
  title: "",
  message: "",
  type: "info" as "info" | "warning" | "danger",
  onConfirm: () => {},
});

const openConfirm = (
  title: string,
  message: string,
  type: "info" | "warning" | "danger",
  callback: () => void
) => {
  confirmState.value = {
    isOpen: true,
    title,
    message,
    type,
    onConfirm: callback,
  };
};

const handleConfirmAction = () => {
  confirmState.value.onConfirm();
  confirmState.value.isOpen = false;
};

// --- Helper Functions ---------------------------------
const getToday = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(
    2,
    "0"
  )}-${String(d.getDate()).padStart(2, "0")}`;
};

const calculateDate = (startDate: string, dayOffset: number) => {
  const date = new Date(startDate);
  date.setDate(date.getDate() + dayOffset);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

// --- State Management --------------------------------
const isLeftPanelOpen = ref(true);
const isRightPanelOpen = ref(true);
const isMobile = ref(false);
const isInitializing = ref(false);
const members = ref<any[]>([]);

const plan = ref<TravelPlan>({
  title: "",
  description: "",
  startDate: getToday(),
  endDate: getToday(),
  totalCost: 0,
  tags: [],
  days: [
    {
      dayNumber: 1,
      date: getToday(),
      title: "Day 1",
      places: [],
      isCollapsed: false,
    },
  ],
});

const searchResults = ref<any[]>([]);
const isSearchMarkersVisible = ref(true);
const thumbnailUrl = ref("");
const thumbnailFile = ref<File | null>(null);

const isDetailModalOpen = ref(false);
const isInviteModalOpen = ref(false);
const targetPlaceForModal = ref<any>(null);

const sidos = ref<any[]>([]);
const contentTypes = ref<any[]>([]);

const targetDayIndex = ref(0);
const isEditingMode = ref(false);
const editingDayIndex = ref(-1);
const editingPlaceIndex = ref(-1);
const currentFocusIndex = ref<number | null>(null);
const expandedDayIndex = ref<number | null>(null);
const drag = ref(false);

// --- Computed Properties -----------------------------
const isOwner = computed(() => {
  if (!userStore.currentUser) return false;
  // 1. 상세 데이터의 userId와 비교
  if (plan.value.userId === userStore.currentUser.id) return true;
  // 2. 멤버 리스트의 OWNER 역할 확인
  const me = members.value.find((m) => m.user_id === userStore.currentUser!.id);
  return me?.role === 'OWNER';
});

const myRole = computed(() => {
  if (isOwner.value) return 'OWNER';
  if (!userStore.currentUser || !members.value) return null;
  const me = members.value.find((m) => m.user_id === userStore.currentUser!.id);
  return me ? me.role : null;
});

const mapPlaces = computed(() => {
  if (currentFocusIndex.value !== null) {
    const day = plan.value.days[currentFocusIndex.value];
    if (!day) return [];
    return day.places.map((place) => ({
      ...place,
      dayIndex: currentFocusIndex.value!,
    }));
  }
  return plan.value.days.flatMap((day, index) =>
    day.places.map((place) => ({
      ...place,
      dayIndex: index,
    }))
  );
});

const calculatedTotalCost = computed(() => {
  return plan.value.days.reduce((total, day) => {
    return (
      total +
      day.places.reduce((dayTotal, place) => dayTotal + (place.cost || 0), 0)
    );
  }, 0);
});

// --- Methods ----------------------------------------
const handleManageButtonClick = () => {
  if (isNew) {
    alert("저장 후 사용 가능합니다.");
  } else {
    isInviteModalOpen.value = true;
  }
};

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768;
};

const fetchMembers = async () => {
  if (isNew || !planId) return;
  try {
    const { data } = await getPlanMembers(planId);
    members.value = data;
  } catch (error) {
    console.error("멤버 목록 로드 실패:", error);
  }
};

// --- Lifecycle Hooks & Watchers ----------------------
onMounted(async () => {
  checkMobile();
  window.addEventListener("resize", checkMobile);
  loadSidos();
  loadContentTypes();

  if (!isNew && planId) {
    try {
      isInitializing.value = true;
      const { data } = await getTravelPlanDetail(planId);

      if (data.days) {
        data.days.forEach((day: any) => {
          if (day.places) {
            day.places.forEach((place: any) => {
              place.contentId = place.attractionId;
            });
          }
        });
      }

      plan.value = data;
      if (data.thumbnailUrl) {
        thumbnailUrl.value = data.thumbnailUrl;
      }

      connectSocket();
      fetchMembers();
    } catch (error) {
      console.error("여행 계획 불러오기 실패:", error);
      alert("여행 계획을 불러올 수 없습니다.");
      router.push("/planner");
    } finally {
      setTimeout(() => {
        isInitializing.value = false;
      }, 500);
    }
  } else {
    // [AI Plan Integration]
    // Pinia Store에서 데이터 확인
    const aiData = plannerStore.pendingAiPlan;
    console.log("PlannerEditor mounted. AI Data (from Store):", aiData);

    if (aiData) {
      // AI 데이터 매핑 (사용자 의사 확인 없이 즉시 적용 - Gateway에서 이미 확인됨)
      plan.value.title = aiData.title;
      plan.value.description = aiData.description;

      // Days & Places 매핑
      plan.value.days = aiData.days.map((day: any) => ({
        dayNumber: day.dayNumber,
        date: calculateDate(getToday(), day.dayNumber - 1),
        title: day.title,
        isCollapsed: false,
        places: day.places.map((place: any) => ({
          id: Date.now() + Math.random().toString(),
          contentId: place.contentId ? String(place.contentId) : "",
          name: place.name,
          contentTypeId: place.contentTypeId || 12,
          address: place.address,
          latitude: Number(place.latitude) || 0,
          longitude: Number(place.longitude) || 0,
          imageUrl: place.imageUrl || undefined,
          memo: place.memo,
          tags: [],
        })),
      }));

      // 날짜 동기화
      if (plan.value.days.length > 0) {
        plan.value.startDate = plan.value.days[0]?.date || getToday();
        plan.value.endDate =
          plan.value.days[plan.value.days.length - 1]?.date || getToday();
      }

      // 사용 후 스토어 초기화
      plannerStore.clearPendingAiPlan();
    } else {
      initDays(); // 일반 생성
    }
  }
});

onUnmounted(() => {
  window.removeEventListener("resize", checkMobile);
  disconnectSocket();
});

watch(isMobile, (newVal) => {
  if (newVal) {
    isLeftPanelOpen.value = false;
    isRightPanelOpen.value = false;
  }
});

watch(
  () => [plan.value.startDate, plan.value.endDate],
  () => {
    if (isInitializing.value) return;
    updateDaysFromDateRange();
  }
);

watch(
  plan,
  () => {
    sendSocketMessage();
  },
  { deep: true }
);

// --- WebSocket Logic ---
const connectSocket = () => {
  const socket = new SockJS("http://localhost:8080/ws-stomp");
  stompClient = Stomp.over(socket);
  stompClient.debug = () => {};

  stompClient.connect({}, () => {
    console.log("WebSocket 연결 성공");

    // 이 플랜에 대한 변경 사항 구독
    stompClient.subscribe(`/sub/plan/${planId}`, (message: any) => {
      const receivedData = JSON.parse(message.body);

      // 내가 보낸 메시지가 아니라면 데이터 갱신
      if (receivedData.sender !== mySessionId) {
        isSyncing.value = true;
        plan.value = receivedData.plan;
        // 썸네일도 동기화
        if (receivedData.plan.thumbnailUrl) {
          thumbnailUrl.value = receivedData.plan.thumbnailUrl;
        }
        setTimeout(() => {
          isSyncing.value = false;
        }, 100);
      }
    });

    // 멤버 초대 거절/수락 알림 구독 (멤버 목록 갱신)
    if (userStore.currentUser) {
      stompClient.subscribe(
        `/sub/user/${userStore.currentUser.id}/notifications`,
        (message: any) => {
          const data = JSON.parse(message.body);
          if (
            data.type === "INVITATION_REJECT" ||
            data.type === "INVITATION_ACCEPT"
          ) {
            fetchMembers();
          }
        }
      );
    }
  });
};

const disconnectSocket = () => {
  if (stompClient) {
    stompClient.disconnect();
  }
};

const sendSocketMessage = () => {
  if (
    stompClient &&
    stompClient.connected &&
    !isSyncing.value &&
    !isInitializing.value
  ) {
    stompClient.send(
      `/pub/plan/${planId}/edit`,
      {},
      JSON.stringify({
        sender: mySessionId,
        plan: plan.value,
      })
    );
  }
};

// --- Scroll Helpers ---
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

const scrollToBottom = () => {
  window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
};

// [Search Logic]
const handleSearch = async (params: any) => {
  try {
    const { data } = await listAttractions(params);
    if (data.status === "success") {
      searchResults.value = data.data.map((item: any) => ({
        no: item.no || item.contentId || item.contentid || item.id,
        title: item.title,
        latitude: item.latitude,
        longitude: item.longitude,
        addr1: item.addr1,
        firstImage: item.firstImage1,
        contentTypeId: item.contentTypeId,
      }));
      isRightPanelOpen.value = true;
    }
  } catch (error) {
    console.error("관광지 검색 실패:", error);
    alert("검색 실패");
  }
};

// [Plan Logic]
const recalculateDates = () => {
  plan.value.days.forEach((day, index) => {
    day.dayNumber = index + 1;
    if (day.title.startsWith("Day ")) {
      day.title = `Day ${index + 1}`;
    }
  });
};

const addDay = () => {
  if (plan.value.days.length === 0) {
    plan.value.days.push({
      dayNumber: 1,
      date: getToday(),
      title: "Day 1",
      places: [],
      isCollapsed: false,
    });
    return;
  }
  const lastDay = plan.value.days[plan.value.days.length - 1];
  const lastDate = lastDay?.date ?? getToday();
  const nextDate = calculateDate(lastDate, 1);
  const nextDayNum = plan.value.days.length + 1;

  plan.value.days.push({
    dayNumber: nextDayNum,
    date: nextDate,
    title: `Day ${nextDayNum}`,
    places: [],
    isCollapsed: false,
  });
};

const deleteDay = (index: number) => {
  const targetDay = plan.value.days[index];
  if (targetDay) {
    openConfirm(
      "일정 삭제",
      `${targetDay.title}의 모든 장소가 삭제됩니다. 정말 삭제하시겠습니까?`,
      "danger",
      () => {
        plan.value.days.splice(index, 1);
        recalculateDates();
        notificationStore.show("성공", "일정이 삭제되었습니다.", "success");
      }
    );
  }
};

// [Methods] - 초기 데이터 로드 Helpers
const loadSidos = async () => {
  try {
    const { data } = await listSidos();
    if (data.status === "success") {
      sidos.value = data.data;
    }
  } catch (error) {
    console.error("시도 목록 로드 실패:", error);
  }
};

const loadContentTypes = async () => {
  try {
    const { data } = await listContentTypes();
    if (data.status === "success") {
      contentTypes.value = data.data;
    }
  } catch (error) {
    console.error("콘텐츠 타입 로드 실패:", error);
  }
};

const initDays = () => {
  const start = new Date(plan.value.startDate);
  const end = new Date(plan.value.endDate);
  const diffTime = Math.abs(end.getTime() - start.getTime());
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;

  plan.value.days = Array.from({ length: diffDays }, (_, i) => ({
    dayNumber: i + 1,
    date: calculateDate(plan.value.startDate, i),
    title: `Day ${i + 1}`,
    places: [],
    isCollapsed: false,
  }));
};

const updateDaysFromDateRange = () => {
  const currentDays = plan.value.days;
  const newDays: typeof currentDays = [];

  const start = new Date(plan.value.startDate);
  const end = new Date(plan.value.endDate);
  const diffTime = Math.abs(end.getTime() - start.getTime());
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;

  for (let i = 0; i < diffDays; i++) {
    const d = new Date(start);
    d.setDate(start.getDate() + i);
    const dateStr = d.toISOString().split("T")[0] || "";

    const existingDay = currentDays.find(
      (day) => day.dayNumber === i + 1 || day.date === dateStr
    );

    if (existingDay) {
      newDays.push({
        ...existingDay,
        dayNumber: i + 1,
        date: dateStr,
        title: existingDay.title || "", // Fallback
        places: existingDay.places || [], // Fallback
      });
    } else {
      newDays.push({
        dayNumber: i + 1,
        date: dateStr,
        title: "",
        places: [],
        isCollapsed: false,
      });
    }
  }

  plan.value.days = newDays;
};

// [Day Reorder Logic]
const handleDayReorder = () => {
  const start = new Date(plan.value.startDate);

  plan.value.days.forEach((day, index) => {
    // 순서 기반 일차(Day Number) 재할당
    day.dayNumber = index + 1;

    // 날짜 재계산
    const newDate = new Date(start);
    newDate.setDate(start.getDate() + index);
    // YYYY-MM-DD 포맷팅
    const offset = newDate.getTimezoneOffset() * 60000;
    const dateStr = new Date(newDate.getTime() - offset)
      .toISOString()
      .split("T")[0];
    day.date = dateStr || "";

    // 내부 장소들의 dayNumber 정보도 갱신
    day.places.forEach((place) => {
      place.dayNumber = day.dayNumber;
    });
  });

  // [Focus Re-sync]
  if (capturedFocusedDay) {
    const newIdx = plan.value.days.findIndex((d) => d === capturedFocusedDay);
    if (newIdx !== -1) {
      currentFocusIndex.value = newIdx;
      expandedDayIndex.value = newIdx;
    }
  }
  capturedFocusedDay = null; // Reset
};

let capturedFocusedDay: any = null;
const handleDragStart = () => {
  drag.value = true;
  // 드래그 시작 시점의 포커스된 Day 객체 저장
  if (currentFocusIndex.value !== null) {
    capturedFocusedDay = plan.value.days[currentFocusIndex.value];
  } else {
    capturedFocusedDay = null;
  }
};

const toggleFocus = (dayIndex: number) => {
  if (expandedDayIndex.value === dayIndex) {
    currentFocusIndex.value = null;
    expandedDayIndex.value = null;
  } else {
    currentFocusIndex.value = dayIndex;
    expandedDayIndex.value = dayIndex;
  }
};

const toggleMapFocusOnly = (dayIndex: number) => {
  if (currentFocusIndex.value === dayIndex) {
    currentFocusIndex.value = null;
    expandedDayIndex.value = null;
  } else {
    currentFocusIndex.value = dayIndex;
    expandedDayIndex.value = null;
  }
};

const openAddModal = (place: any) => {
  isEditingMode.value = false;
  targetPlaceForModal.value = place;

  if (currentFocusIndex.value !== null) {
    targetDayIndex.value = currentFocusIndex.value;
  } else if (expandedDayIndex.value !== null) {
    targetDayIndex.value = expandedDayIndex.value;
  } else {
    targetDayIndex.value = 0;
  }

  isDetailModalOpen.value = true;
};

const openEditModal = (place: Place, dayIdx: number, placeIdx: number) => {
  isEditingMode.value = true;
  editingDayIndex.value = dayIdx;
  editingPlaceIndex.value = placeIdx;
  targetPlaceForModal.value = { ...place };
  isDetailModalOpen.value = true;
};

const handleModalSave = (enrichedPlace: any) => {
  if (isEditingMode.value) {
    const day = plan.value.days[editingDayIndex.value];
    const targetPlace = day?.places[editingPlaceIndex.value];
    if (day && targetPlace) {
      Object.assign(targetPlace, {
        memo: enrichedPlace.memo,
        cost: Number(enrichedPlace.cost),
        tags: enrichedPlace.tags,
      });
    }
  } else {
    const destinationDayIndex =
      enrichedPlace.targetDayIndex === undefined
        ? targetDayIndex.value
        : Number(enrichedPlace.targetDayIndex);

    if (plan.value.days[destinationDayIndex]) {
      const newPlace: Place = {
        id: Date.now().toString(),
        contentId:
          enrichedPlace.contentId ||
          enrichedPlace.contentid ||
          enrichedPlace.no,
        name: enrichedPlace.name || enrichedPlace.title,
        contentTypeId: enrichedPlace.contentTypeId || 12,
        address: enrichedPlace.address || enrichedPlace.addr1,
        latitude: Number(
          enrichedPlace.latitude || enrichedPlace.y || enrichedPlace.mapy
        ),
        longitude: Number(
          enrichedPlace.longitude || enrichedPlace.x || enrichedPlace.mapx
        ),
        imageUrl:
          enrichedPlace.imageUrl ||
          enrichedPlace.firstImage ||
          enrichedPlace.first_image,
        memo: enrichedPlace.memo || "",
        cost: Number(enrichedPlace.cost) || 0,
        tags: enrichedPlace.tags || [],
      };
      plan.value.days[destinationDayIndex].places.push(newPlace);
      if (!isLeftPanelOpen.value) isLeftPanelOpen.value = true;
    }
  }

  isDetailModalOpen.value = false;
  targetPlaceForModal.value = null;
  isEditingMode.value = false;
  editingDayIndex.value = -1;
  editingPlaceIndex.value = -1;
};

const deletePlace = (dayIndex: number, placeId: string) => {
  const dayPlan = plan.value.days[dayIndex];
  if (!dayPlan) return;

  dayPlan.places = dayPlan.places.filter((p) => p.id !== placeId);
};

const savePlan = async () => {
  if (!plan.value.title) {
    notificationStore.show("알림", "여행 제목을 입력해주세요.", "info");
    return;
  }

  try {
    // 저장 전, 드래그로 변경된 순서와 Day 정보를 명시적으로 재할당
    plan.value.days.forEach((day) => {
      day.places.forEach((place, pIdx) => {
        place.dayNumber = day.dayNumber; // 이동된 Day 업데이트
        place.orderIndex = pIdx; // 순서 업데이트
      });
    });

    plan.value.totalCost = calculatedTotalCost.value;
    const payload = { ...plan.value };
    
    if (isNew) {
      // 새 계획 생성
      const response = await createTravelPlan(payload);
      // 백엔드에서 Map.of("planId", planId)로 보내므로 response.data.planId를 사용
      const newId = response.data.planId;
      
      notificationStore.show("성공", "여행 계획이 저장되었습니다.", "success");
      
      if (newId) {
        // 목록으로 나가지 않고, 방금 생성된 ID의 편집 페이지로 주소 전환
        router.replace(`/planner/${newId}`);
        // 주소만 바뀌면 컴포넌트가 재사용되어 데이터가 안 불러와질 수 있으므로 새로고침
        setTimeout(() => {
          window.location.reload();
        }, 500);
      } else {
        router.replace("/planner");
      }
    } else if (planId) {
      // 기존 계획 수정
      await updateTravelPlan(planId, payload);
      notificationStore.show("성공", "여행 계획이 수정되었습니다.", "success");
      // 수정 시엔 목록으로 나가거나 그대로 머물 수 있음 (사용자 선택에 따라)
      router.push("/planner");
    }
  } catch (error) {
    console.error("저장 실패:", error);
    notificationStore.show(
      "실패",
      "저장에 실패했습니다. 잠시 후 다시 시도해주세요.",
      "error"
    );
  }
};

const handleImageUpload = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (file) {
    if (file.size > 10 * 1024 * 1024) {
      notificationStore.show(
        "알림",
        "파일 크기는 10MB 이하만 가능합니다.",
        "warning"
      );
      return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
      const { data } = await uploadImage(formData);
      thumbnailUrl.value = data.url;
      plan.value.thumbnailUrl = data.url;
      console.log("업로드 성공:", data.url);
      notificationStore.show("성공", "이미지가 업로드되었습니다.", "success");
    } catch (error) {
      console.error("이미지 업로드 실패:", error);
      notificationStore.show("실패", "이미지 업로드에 실패했습니다.", "error");
    }
  }
};

const removeThumbnail = () => {
  thumbnailUrl.value = "";
  thumbnailFile.value = null;
};

const handlePlaceClick = (item: any) => {
  mapRef.value?.selectMarker(item.no);

  if (isMobile.value) {
    isRightPanelOpen.value = false;
  }
};

// --- Image Helper -----------------------------------
const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src = "/images/no-image-placeholder.png";
  target.onerror = null; // Prevent infinite loop
};

const handleQuickAdd = (item: any) => {
  let targetIdx = 0;
  if (currentFocusIndex.value !== null) {
    targetIdx = currentFocusIndex.value;
  } else if (expandedDayIndex.value !== null) {
    targetIdx = expandedDayIndex.value;
  }

  const targetDay = plan.value.days[targetIdx];
  if (!targetDay) return;

  const newPlace: Place = {
    id: Date.now().toString(),
    contentId: item.contentId || item.no,
    name: item.title,
    contentTypeId: item.contentTypeId || 12,
    address: item.addr1,
    latitude: Number(item.latitude || item.mapy),
    longitude: Number(item.longitude || item.mapx),
    imageUrl: item.firstImage || item.first_image,
    memo: "",
    cost: 0,
    tags: [],
  };

  targetDay.places.push(newPlace);
  if (!isLeftPanelOpen.value) isLeftPanelOpen.value = true;
};
</script>
<template>
  <div class="relative w-full h-[calc(100vh-64px)] overflow-hidden bg-gray-100">
    <!-- 배경 지도 (전체 화면) -->
    <div class="absolute inset-0 z-0">
      <CommonMap
        ref="mapRef"
        :attractions="isSearchMarkersVisible ? searchResults : []"
        :places="mapPlaces"
        :focusDayIndex="currentFocusIndex"
        class="w-full h-full"
      />
    </div>

    <!-- 상단 그라디언트 오버레이 -->
    <div
      class="absolute top-0 left-0 right-0 h-32 bg-gradient-to-b from-white/90 via-white/50 to-transparent z-10 pointer-events-none"
    ></div>

    <!-- 플래너 에디터 패널 (반응형) -->
    <div
      class="z-20 flex flex-col bg-white/90 backdrop-blur-md shadow-2xl transition-all duration-300 ease-in-out border border-white/50 fixed bottom-0 left-0 right-0 w-full rounded-t-3xl max-h-[85vh] md:absolute md:top-4 md:left-4 md:bottom-4 md:right-auto md:w-[390px] lg:w-[450px] 2xl:w-[520px] md:h-auto md:max-h-none md:rounded-2xl md:rounded-bl-2xl"
      :class="[
        isLeftPanelOpen
          ? isMobile
            ? 'h-[80vh]'
            : 'translate-x-0'
          : isMobile
          ? 'h-[140px]'
          : 'md:-translate-x-[410px] lg:-translate-x-[470px] 2xl:-translate-x-[540px]',
      ]"
    >
      <!-- 모바일 핸들 바 -->
      <div
        @click="isLeftPanelOpen = !isLeftPanelOpen"
        class="md:hidden w-full h-8 flex items-center justify-center cursor-pointer active:opacity-70"
      >
        <div class="w-12 h-1.5 bg-gray-300 rounded-full"></div>
      </div>

      <!-- 데스크탑 패널 토글 버튼 -->
      <button
        @click="isLeftPanelOpen = !isLeftPanelOpen"
        class="hidden md:flex absolute -right-8 top-1/2 -translate-y-1/2 w-8 h-24 bg-blue-600 shadow-xl rounded-r-2xl items-center justify-center text-white hover:w-10 hover:bg-blue-700 transition-all z-10"
        title="패널 토글"
      >
        <component :is="isLeftPanelOpen ? ChevronLeft : Menu" class="w-6 h-6" />
      </button>

      <!-- 패널 내용 -->
      <div class="flex-1 overflow-y-auto p-6 scrollbar-hide pt-2 md:pt-6 pb-24">
        <!-- 커버 이미지 및 제목 영역 -->
        <div
          :class="{ 'hidden md:block': !isLeftPanelOpen }"
          class="mb-4 md:mb-8 transition-all"
        >
          <!-- 커버 이미지 영역 (복구됨) -->
          <div
            class="relative h-32 md:h-48 rounded-xl overflow-hidden bg-gray-100 group mb-4 shadow-inner"
          >
            <img
              v-if="thumbnailUrl"
              :src="thumbnailUrl"
              class="w-full h-full object-cover"
            />
            <div
              v-else
              class="w-full h-full flex items-center justify-center text-gray-400"
            >
              <ImageIcon class="w-8 h-8 opacity-50" />
            </div>
            <!-- 업로드 오버레이 -->
            <div
              class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2"
            >
              <label
                class="px-3 py-1.5 bg-white rounded-full text-xs font-bold cursor-pointer hover:bg-gray-100 flex items-center gap-1"
              >
                <Upload class="w-3 h-3" /> 변경
                <input
                  type="file"
                  class="hidden"
                  accept="image/*"
                  @change="handleImageUpload"
                />
              </label>
              <button
                v-if="thumbnailUrl"
                @click="removeThumbnail"
                class="px-3 py-1.5 bg-white text-red-500 rounded-full text-xs font-bold hover:bg-red-50"
              >
                삭제
              </button>
            </div>
          </div>

          <div class="flex items-center gap-2 mb-2">
            <input
              v-model="plan.title"
              placeholder="여행 제목"
              class="flex-1 text-2xl md:text-3xl font-black bg-transparent border-none p-0 focus:ring-0 placeholder-gray-400 text-center md:text-left min-w-0"
            />
            <!-- 멤버 관리/목록 버튼 -->
            <button
              @click="handleManageButtonClick"
              :disabled="isNew"
              class="flex-shrink-0 p-2 bg-blue-50 text-blue-600 rounded-lg hover:bg-blue-100 transition-colors shadow-sm disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1"
              :title="
                isNew && isOwner
                  ? '계획을 저장한 후 멤버를 초대/관리할 수 있습니다.'
                  : isOwner
                  ? '멤버 관리'
                  : '멤버 목록 보기'
              "
            >
              <component
                :is="isOwner ? UserPlus : Users"
                class="w-5 h-5"
              />
              <span class="text-sm font-semibold hidden sm:inline">{{
                isOwner ? "관리" : "목록"
              }}</span>
            </button>
          </div>

          <!-- 여행 설명 -->
          <div class="flex items-center justify-center md:block mb-4">
            <textarea
              v-model="plan.description"
              placeholder="이 여행에 대한 간단한 설명을 남겨주세요."
              class="w-full bg-gray-50 border border-gray-100 rounded-xl p-3 text-gray-700 hover:bg-white hover:border-gray-200 focus:bg-white focus:border-blue-300 focus:ring-4 focus:ring-blue-50/50 focus:outline-none placeholder-gray-400 resize-none text-center md:text-left text-sm transition-all duration-200 shadow-sm"
              rows="2"
            ></textarea>
          </div>

          <div class="mb-4 w-full">
            <TagSelector
              :selected-tags="plan.tags"
              @update:selectedTags="plan.tags = $event"
            />
          </div>

          <!-- 여행 요약 통계 -->
          <div
            class="flex gap-4 text-sm text-gray-600 bg-gray-50/80 p-3 rounded-lg border border-gray-100 justify-center md:justify-start"
          >
            <div class="flex items-center gap-1">
              <Calendar class="w-4 h-4 text-blue-500" />
              <span>{{ plan.days.length }}일</span>
            </div>
            <div class="w-px h-3 bg-gray-300"></div>
            <div class="flex items-center gap-1">
              <span class="font-bold text-green-600">₩</span>
              <span>{{ calculatedTotalCost.toLocaleString() }}원</span>
            </div>
          </div>
        </div>

        <!-- 일정 목록 (드래그 가능) -->
        <!-- 일정 목록 (드래그 가능) -->
        <VueDraggable
          v-model="plan.days"
          item-key="dayNumber"
          handle=".day-handle"
          class="space-y-6"
          ghost-class="day-ghost"
          drag-class="day-drag-item"
          @start="handleDragStart"
          @end="handleDayReorder"
        >
          <template #item="{ element: dayPlan, index: dayIndex }">
            <div
              class="bg-white rounded-xl border border-gray-100 shadow-sm p-4 cursor-pointer hover:shadow-md transition-all duration-300"
              :class="{
                'ring-2 ring-blue-500 border-transparent':
                  expandedDayIndex === dayIndex,
              }"
              @click="toggleFocus(dayIndex)"
            >
              <!-- 날짜 헤더 (드래그 핸들) -->
              <div
                class="flex items-center justify-between mb-4 pb-2 border-b border-gray-50 day-handle cursor-grab active:cursor-grabbing"
              >
                <div class="flex items-center gap-3">
                  <span
                    class="w-8 h-8 rounded-lg flex items-center justify-center font-bold text-sm transition-all duration-300 transform active:scale-95 cursor-pointer"
                    :class="
                      currentFocusIndex === dayIndex
                        ? 'bg-blue-500 text-white shadow-md scale-110'
                        : 'bg-blue-100 text-blue-600 hover:bg-blue-200'
                    "
                    @click.stop="toggleMapFocusOnly(dayIndex)"
                    title="지도를 이 일정에만 집중하기"
                    >{{ dayPlan.dayNumber }}</span
                  >
                  <div>
                    <input
                      v-model="dayPlan.title"
                      class="font-bold text-lg bg-transparent border border-transparent rounded-md px-1 -ml-1 hover:bg-gray-100 hover:border-gray-200 focus:bg-white focus:border-blue-300 focus:ring-2 focus:ring-blue-100 focus:outline-none transition-all w-40 text-gray-800 placeholder-gray-300"
                      placeholder="일정 제목"
                      @click.stop
                    />
                    <div class="flex items-center gap-1">
                      <input
                        type="date"
                        v-model="dayPlan.date"
                        class="block text-xs font-medium text-gray-400 bg-transparent border border-transparent rounded px-1 -ml-1 hover:bg-gray-100 hover:text-gray-600 focus:bg-white focus:text-gray-800 focus:border-blue-300 focus:ring-1 focus:ring-blue-100 focus:outline-none transition-all cursor-pointer"
                        @click.stop="(e: any) => e.target.showPicker && e.target.showPicker()"
                      />
                    </div>
                  </div>
                </div>
                <button
                  v-if="plan.days.length > 1"
                  @click.stop="deleteDay(dayIndex)"
                  class="text-gray-400 hover:text-red-600 hover:bg-red-50 p-1 rounded-md transition-colors"
                  title="일정 삭제"
                >
                  <Trash2 class="w-4 h-4" />
                </button>
              </div>

              <!-- 장소 목록 (아코디언 본문: expandedDayIndex에 따라 표시) -->
              <div
                v-show="
                  expandedDayIndex === null || expandedDayIndex === dayIndex
                "
              >
                <VueDraggable
                  v-model="dayPlan.places"
                  group="places"
                  item-key="id"
                  class="space-y-3"
                  ghost-class="ghost"
                  drag-class="drag-item"
                  @start="drag = true"
                  @end="drag = false"
                >
                  <template #item="{ element: place, index: placeIdx }">
                    <PlaceBlock
                      :place="place"
                      :index="placeIdx"
                      @delete="() => deletePlace(dayIndex, place.id)"
                      @edit="openEditModal(place, dayIndex, placeIdx)"
                      class="mb-3 last:mb-0 cursor-pointer hover:shadow-md transition-all"
                      @click.stop="openEditModal(place, dayIndex, placeIdx)"
                    />
                  </template>
                </VueDraggable>

                <div
                  v-if="dayPlan.places.length === 0"
                  class="text-center py-4 text-gray-400 text-xs border border-dashed border-gray-200 rounded-lg"
                >
                  장소를 추가해보세요
                </div>
              </div>

              <!-- 접힌 상태 메시지 -->
              <div
                v-show="
                  expandedDayIndex !== null && expandedDayIndex !== dayIndex
                "
                class="py-3 px-4 text-center text-gray-600 bg-gray-50 hover:bg-gray-100 transition-colors text-sm font-semibold flex items-center justify-center gap-2 rounded-lg mt-2 cursor-pointer"
              >
                <MapPin class="w-4 h-4 text-blue-500" />
                <span
                  >총
                  <span class="text-blue-600">{{ dayPlan.places.length }}</span
                  >개 장소</span
                >
                <ChevronDown class="w-4 h-4 text-gray-400" />
              </div>
            </div>
          </template>
        </VueDraggable>

        <button
          @click="addDay"
          class="w-full py-3 border-2 border-dashed border-gray-300 rounded-xl text-gray-400 font-bold hover:border-blue-400 hover:text-blue-500 hover:bg-blue-50 transition-all flex items-center justify-center gap-2"
        >
          <Plus class="w-5 h-5" /> 일정 추가
        </button>
      </div>
      <button
        @click="savePlan"
        class="absolute bottom-6 right-6 h-14 px-6 bg-blue-600 hover:bg-blue-700 text-white rounded-full font-bold shadow-2xl shadow-blue-400/50 transition-all flex items-center justify-center gap-2 active:scale-95 z-20 hover:-translate-y-1"
        title="여행 계획 저장"
      >
        <Save class="w-6 h-6" />
        <span class="hidden md:inline">저장</span>
      </button>
    </div>

    <!-- 우측 패널: 검색 및 결과 (반응형 툴팁) -->
    <div
      class="absolute z-20 flex flex-col gap-2 pointer-events-none transition-all duration-300 ease-in-out w-[90%] left-1/2 -translate-x-1/2 top-4 md:w-auto md:left-auto md:translate-x-0 md:top-4 md:right-4 md:items-end"
    >
      <!-- 검색바 (항상 표시, 클릭 가능) -->
      <div
        class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] 2xl:w-[520px] shadow-xl rounded-xl overflow-hidden transition-all duration-300"
      >
        <AttractionSearchForm
          @search="handleSearch"
          @reset="searchResults = []"
        />
      </div>

      <!-- 접힌 상태: 결과 보기 버튼 -->
      <div
        v-if="searchResults.length > 0 && !isRightPanelOpen"
        class="pointer-events-auto"
      >
        <button
          @click="isRightPanelOpen = true"
          class="flex items-center gap-2 px-4 py-2 bg-white/90 backdrop-blur-md text-blue-600 font-bold text-sm rounded-full shadow-lg hover:bg-blue-50 transition-all border border-blue-100"
        >
          <List class="w-4 h-4" />
          검색 결과 {{ searchResults.length }}건 보기
          <ChevronDown class="w-4 h-4" />
        </button>
      </div>

      <!-- 펼친 상태: 검색 결과 목록 (접기 가능) -->
      <transition name="slide-fade">
        <div
          v-if="searchResults.length > 0 && isRightPanelOpen"
          class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] 2xl:w-[520px] bg-white/90 backdrop-blur-md rounded-xl shadow-2xl border border-white/50 flex flex-col max-h-[60vh] md:max-h-[calc(100vh-280px)] transition-all duration-300"
        >
          <!-- 헤더 -->
          <div
            class="p-4 bg-white/50 border-b border-gray-100/50 flex justify-between items-center backdrop-blur-sm sticky top-0 z-10"
          >
            <div class="flex items-center gap-2">
              <span class="text-base font-bold text-gray-800"
                >검색 결과 {{ searchResults.length }}건</span
              >
            </div>
            <div class="flex items-center gap-2">
              <!-- 접기 버튼 -->
              <button
                @click="isRightPanelOpen = false"
                class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-600 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5"
              >
                <ChevronUp class="w-4 h-4" />
                접기
              </button>
              <!-- 마커 토글 버튼 (초기화 대신 사용) -->
              <button
                @click="isSearchMarkersVisible = !isSearchMarkersVisible"
                class="px-4 py-2 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5"
                :class="
                  isSearchMarkersVisible
                    ? 'bg-blue-50 hover:bg-blue-100 text-blue-600'
                    : 'bg-gray-100 hover:bg-gray-200 text-gray-500'
                "
              >
                <component
                  :is="isSearchMarkersVisible ? Eye : EyeOff"
                  class="w-4 h-4"
                />
                {{ isSearchMarkersVisible ? "핀 숨기기" : "핀 보이기" }}
              </button>
            </div>
          </div>

          <div class="flex-1 overflow-y-auto p-3 scrollbar-hide space-y-3">
            <div
              v-for="item in searchResults"
              :key="item.no"
              class="flex gap-4 p-3 bg-white rounded-xl border border-gray-100 hover:border-blue-300 hover:shadow-lg transition-all group cursor-pointer items-center"
              @click="handlePlaceClick(item)"
            >
              <img
                :src="item.firstImage || '/images/no-image-placeholder.png'"
                @error="handleImageError"
                class="w-20 h-20 rounded-lg bg-gray-200 object-cover shrink-0 shadow-sm"
              />
              <div
                class="flex-1 min-w-0 flex flex-col justify-center text-left gap-1"
              >
                <div class="font-bold text-base text-gray-800 truncate">
                  {{ item.title }}
                </div>
                <div class="text-sm text-gray-500 truncate">
                  {{ item.addr1 }}
                </div>
              </div>
              <!-- 추가 버튼 (우측) -->
              <div class="ml-auto shrink-0 flex items-center gap-1">
                <!-- 장소 바로 담기 버튼 -->
                <button
                  @click.stop="handleQuickAdd(item)"
                  class="w-8 h-8 bg-gray-100 text-gray-700 rounded-full hover:bg-black hover:text-white transition-all flex items-center justify-center shadow-sm"
                  title="바로 담기"
                >
                  <Zap class="w-4 h-4" />
                </button>

                <!-- 기존 상세 입력 후 담기 버튼 -->
                <button
                  @click.stop="openAddModal(item)"
                  class="w-10 h-10 bg-blue-50 text-blue-600 rounded-full hover:bg-blue-500 hover:text-white transition-all flex items-center justify-center shadow-sm"
                  title="상세 입력 후 담기"
                >
                  <Plus class="w-5 h-5" />
                </button>
              </div>
            </div>
          </div>
        </div>
      </transition>
    </div>

    <!-- 스크롤 내비게이션 컨트롤 (리모컨) - 하단 중앙 -->
    <div
      class="hidden md:flex absolute bottom-6 left-1/2 -translate-x-1/2 z-50 items-center gap-1 bg-gray-900/90 backdrop-blur-md p-1.5 rounded-full shadow-2xl border border-white/20 hover:scale-105 transition-transform duration-200"
    >
      <!-- 맨 위로 -->
      <button
        @click="scrollToTop"
        class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"
        title="맨 위로"
      >
        <ArrowUp class="w-5 h-5" />
      </button>

      <!-- 구분선 -->
      <div class="w-px h-5 bg-white/20"></div>

      <!-- 맨 아래로 -->
      <button
        @click="scrollToBottom"
        class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"
        title="맨 아래로"
      >
        <ArrowDown class="w-5 h-5" />
      </button>
    </div>

    <!-- 장소 상세 모달 -->
    <PlaceDetailModal
      v-if="isDetailModalOpen && targetPlaceForModal"
      :place="targetPlaceForModal"
      :days="plan.days"
      :initial-day-index="targetDayIndex"
      :is-edit-mode="isEditingMode"
      @close="isDetailModalOpen = false"
      @save="handleModalSave"
    />

    <!-- 멤버 초대 모달 -->
    <InviteMemberModal
      v-if="!isNew"
      :isOpen="isInviteModalOpen"
      :planId="planId"
      :members="members"
      :my-role="myRole"
      @close="isInviteModalOpen = false"
      @member-invited="fetchMembers"
      @member-removed="fetchMembers"
    />

    <!-- Confirm Modal -->
    <ConfirmModal
      :isOpen="confirmState.isOpen"
      :title="confirmState.title"
      :message="confirmState.message"
      :type="confirmState.type"
      @close="confirmState.isOpen = false"
      @confirm="handleConfirmAction"
    />
  </div>
</template>

<style scoped>
/* 커스텀 스크롤바 숨김 처리 */
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* 트랜지션 효과 */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
}
.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
}

/* 드래그 앤 드롭 스타일 */
.ghost {
  opacity: 0.4;
  background: #dbeafe; /* blue-100 */
  border: 2px dashed #3b82f6; /* blue-500 */
  border-radius: 0.75rem;
}

/* 드래그 중인 실제 아이템 */
.drag-item {
  opacity: 1; /* 투명도 원복 */
  transform: scale(1.02) rotate(2deg); /* 살짝 커지면서 기울기 */
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1),
    0 10px 10px -5px rgba(0, 0, 0, 0.04); /* shadow-xl */
  z-index: 50; /* 다른 요소보다 위에 표시 */
  cursor: grabbing; /* 꽉 쥔 손 모양 */
}

/* Day 드래그 스타일 (일정 박스) */
.day-ghost {
  opacity: 0.3;
  background: #f3f4f6; /* gray-100 */
  border: 3px dashed #9ca3af; /* gray-400 */
  border-radius: 1rem;
  min-height: 100px;
}

.day-drag-item {
  opacity: 1;
  transform: scale(1.01) rotate(1deg);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25); /* shadow-2xl */
  z-index: 100;
  cursor: grabbing;
}
</style>
