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
import { usePlannerStore } from "@/stores/planner";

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

// --- Store Setup --------------------------------------
const userStore = useUserStore();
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
const activeUsers = ref<any[]>([]);
const remoteActivities = ref<Record<string, any>>({});

// 나를 제외한 다른 접속자 목록
const otherActiveUsers = computed(() => {
  if (!userStore.currentUser) return [];
  return activeUsers.value.filter(u => u.userId !== userStore.currentUser!.id);
});

// 접속자 명단이 바뀌면, 나간 사람의 활동 기록은 즉시 삭제
watch(activeUsers, (newUsers) => {
  const activeSessionIds = new Set(newUsers.map(u => u.sessionId));
  Object.keys(remoteActivities.value).forEach(sessionId => {
    if (!activeSessionIds.has(sessionId)) {
      delete remoteActivities.value[sessionId];
    }
  });
}, { deep: true });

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
  if (plan.value.userId === userStore.currentUser.id) return true;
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
    notificationStore.show("알림", "저장 후 사용 가능합니다.", "info");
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
      notificationStore.show("오류", "여행 계획을 불러올 수 없습니다.", "error");
      router.push("/planner");
    } finally {
      setTimeout(() => {
        isInitializing.value = false;
      }, 500);
    }
  } else {
    // AI 플랜 통합
    const aiData = plannerStore.pendingAiPlan;
    if (aiData) {
      plan.value.title = aiData.title;
      plan.value.description = aiData.description;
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

      if (plan.value.days.length > 0) {
        plan.value.startDate = plan.value.days[0]?.date || getToday();
        plan.value.endDate = plan.value.days[plan.value.days.length - 1]?.date || getToday();
      }
      plannerStore.clearPendingAiPlan();
    } else {
      initDays();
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
    if (isInitializing.value || isSyncing.value) return;
    updateDaysFromDateRange();
  }
);

// 실시간 데이터 변경 감시
watch(
  () => plan.value,
  () => {
    if (!isSyncing.value && !isInitializing.value) {
      sendSocketMessage();
    }
  },
  { deep: true }
);

watch(() => plan.value.title, () => {
  if (!isSyncing.value && !isInitializing.value) {
    sendActivity("TYPING", "title");
    setTimeout(() => sendActivity("CLEAR"), 3000);
  }
});

watch(() => plan.value.description, () => {
  if (!isSyncing.value && !isInitializing.value) {
    sendActivity("TYPING", "description");
    setTimeout(() => sendActivity("CLEAR"), 3000);
  }
});

// --- WebSocket Logic ---
const connectSocket = () => {
  if (isNew || (stompClient && stompClient.connected)) return;

  const serverUrl = (import.meta.env.VITE_VUE_API_URL || "http://localhost:8080/api").replace("/api", "");
  const socket = new SockJS(`${serverUrl}/ws-stomp`);
  stompClient = Stomp.over(socket);
  stompClient.debug = () => {}; 

  stompClient.connect({}, () => {
    console.log(`[Collaboration] WebSocket Connected to Plan: ${planId}`);

    // 1. 플랜 데이터 동기화 구독
    stompClient.subscribe(`/sub/plan/${planId}`, (message: any) => {
      const receivedData = JSON.parse(message.body);
      if (receivedData.sender !== mySessionId) {
        // 데이터가 실제로 변경되었는지 간단히 확인 (깊은 비교는 성능 이슈 가능성 있으나 현재 규모에선 OK)
        if (receivedData.plan && JSON.stringify(receivedData.plan) !== JSON.stringify(plan.value)) {
          isSyncing.value = true;
          plan.value = JSON.parse(JSON.stringify(receivedData.plan));
          if (receivedData.plan.thumbnailUrl) {
            thumbnailUrl.value = receivedData.plan.thumbnailUrl;
          }
          setTimeout(() => { isSyncing.value = false; }, 300);
        }
      }
    });

    // 2. 접속자 목록 구독
    stompClient.subscribe(`/sub/plan/${planId}/users`, (message: any) => {
      activeUsers.value = JSON.parse(message.body);
    });

    // 3. 활동 상태 구독
    stompClient.subscribe(`/sub/plan/${planId}/activity`, (message: any) => {
      const activity = JSON.parse(message.body);
      if (activity.sender !== mySessionId) {
        if (activity.type === "CLEAR") {
          delete remoteActivities.value[activity.sender];
        } else {
          remoteActivities.value[activity.sender] = activity;
        }
      }
    });

    // 4. 멤버 알림 구독
    if (userStore.currentUser) {
      stompClient.subscribe(
        `/sub/user/${userStore.currentUser.id}/notifications`,
        (message: any) => {
          const data = JSON.parse(message.body);
          if (data.type === "INVITATION_REJECT" || data.type === "INVITATION_ACCEPT") {
            fetchMembers();
          }
        }
      );

      // 입장 알림 발송
      stompClient.send(`/pub/plan/${planId}/join`, {}, JSON.stringify({
        sessionId: mySessionId,
        userId: userStore.currentUser.id,
        nickname: userStore.currentUser.nickname,
        profileImage: userStore.currentUser.profileImage
      }));
    }
  }, (error: any) => {
    console.error("[Collaboration] WebSocket error:", error);
    setTimeout(connectSocket, 5000);
  });
};

const disconnectSocket = () => {
  if (stompClient && stompClient.connected) {
    console.log("[Collaboration] Disconnecting WebSocket...");
    stompClient.send(`/pub/plan/${planId}/leave`, {}, {});
    stompClient.disconnect();
  }
};

let sendTimeout: any = null;
const sendSocketMessage = () => {
  if (isNew || !stompClient?.connected || isSyncing.value || isInitializing.value) return;

  clearTimeout(sendTimeout);
  sendTimeout = setTimeout(() => {
    try {
      stompClient.send(
        `/pub/plan/${planId}/edit`,
        {},
        JSON.stringify({
          sender: mySessionId,
          plan: plan.value,
        })
      );
    } catch (err) {
      console.error("[Collaboration] Send failed:", err);
    }
  }, 200);
};

const sendActivity = (type: string, targetId?: string) => {
  if (isNew || !stompClient?.connected || isSyncing.value || isInitializing.value) return;
  
  stompClient.send(
    `/pub/plan/${planId}/activity`,
    {},
    JSON.stringify({
      sender: mySessionId,
      nickname: userStore.currentUser?.nickname,
      type,
      targetId,
    })
  );
};

const getRemoteEditors = (targetId: string) => {
  return Object.values(remoteActivities.value).filter(a => a.targetId === targetId);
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
    plan.value.endDate = getToday();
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
  
  // 종료일 업데이트
  plan.value.endDate = nextDate;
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
        
        // 종료일 재계산
        if (plan.value.days.length > 0) {
          plan.value.endDate = plan.value.days[plan.value.days.length - 1]?.date || "";
        }
        
        notificationStore.show("성공", "일정이 삭제되었습니다.", "success");
      }
    );
  }
};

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
        title: existingDay.title || "", 
        places: existingDay.places || [], 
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

const handleDayReorder = () => {
  const start = new Date(plan.value.startDate);

  plan.value.days.forEach((day, index) => {
    day.dayNumber = index + 1;
    const newDate = new Date(start);
    newDate.setDate(start.getDate() + index);
    const offset = newDate.getTimezoneOffset() * 60000;
    const dateStr = new Date(newDate.getTime() - offset).toISOString().split("T")[0];
    day.date = dateStr || "";
    day.places.forEach((place) => {
      place.dayNumber = day.dayNumber;
    });
  });

  if (capturedFocusedDay) {
    const newIdx = plan.value.days.findIndex((d) => d === capturedFocusedDay);
    if (newIdx !== -1) {
      currentFocusIndex.value = newIdx;
      expandedDayIndex.value = newIdx;
    }
  }
  capturedFocusedDay = null;
  sendActivity("CLEAR");
};

let capturedFocusedDay: any = null;
const handleDragStart = () => {
  drag.value = true;
  if (currentFocusIndex.value !== null) {
    capturedFocusedDay = plan.value.days[currentFocusIndex.value];
    sendActivity("DRAG", `day-${currentFocusIndex.value}`);
  } else {
    capturedFocusedDay = null;
    sendActivity("DRAG", "days");
  }
};

const toggleFocus = (dayIndex: number) => {
  if (expandedDayIndex.value === dayIndex) {
    currentFocusIndex.value = null;
    expandedDayIndex.value = null;
    sendActivity("CLEAR");
  } else {
    currentFocusIndex.value = dayIndex;
    expandedDayIndex.value = dayIndex;
    sendActivity("EDIT", `day-${dayIndex}`);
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
  sendActivity("EDIT", `place-${place.id}`);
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
        contentId: enrichedPlace.contentId || enrichedPlace.contentid || enrichedPlace.no,
        name: enrichedPlace.name || enrichedPlace.title,
        contentTypeId: enrichedPlace.contentTypeId || 12,
        address: enrichedPlace.address || enrichedPlace.addr1,
        latitude: Number(enrichedPlace.latitude || enrichedPlace.y || enrichedPlace.mapy),
        longitude: Number(enrichedPlace.longitude || enrichedPlace.x || enrichedPlace.mapx),
        imageUrl: enrichedPlace.imageUrl || enrichedPlace.firstImage || enrichedPlace.first_image,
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
  sendActivity("CLEAR");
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
    plan.value.days.forEach((day) => {
      day.places.forEach((place, pIdx) => {
        place.dayNumber = day.dayNumber;
        place.orderIndex = pIdx;
      });
    });

    plan.value.totalCost = calculatedTotalCost.value;
    const payload = { ...plan.value };
    
    if (isNew) {
      const response = await createTravelPlan(payload);
      const newId = response.data.planId;
      notificationStore.show("성공", "여행 계획이 저장되었습니다.", "success");
      if (newId) {
        router.replace(`/planner/${newId}`);
        setTimeout(() => { window.location.reload(); }, 500);
      } else {
        router.replace("/planner");
      }
    } else if (planId) {
      await updateTravelPlan(planId, payload);
      notificationStore.show("성공", "여행 계획이 수정되었습니다.", "success");
    }
  } catch (error) {
    console.error("저장 실패:", error);
    notificationStore.show("실패", "저장에 실패했습니다. 잠시 후 다시 시도해주세요.", "error");
  }
};

const handleImageUpload = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (file) {
    if (file.size > 10 * 1024 * 1024) {
      notificationStore.show("알림", "파일 크기는 10MB 이하만 가능합니다.", "warning");
      return;
    }
    const formData = new FormData();
    formData.append("file", file);
    try {
      const { data } = await uploadImage(formData);
      thumbnailUrl.value = data.url;
      plan.value.thumbnailUrl = data.url;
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
  if (isMobile.value) isRightPanelOpen.value = false;
};

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src = "/images/no-image-placeholder.png";
  target.onerror = null;
};

const handleQuickAdd = (item: any) => {
  let targetIdx = currentFocusIndex.value ?? expandedDayIndex.value ?? 0;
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
    <div class="absolute top-0 left-0 right-0 h-32 bg-gradient-to-b from-white/90 via-white/50 to-transparent z-10 pointer-events-none"></div>

    <!-- 플래너 에디터 패널 -->
    <div
      class="z-20 flex flex-col bg-white/90 backdrop-blur-md shadow-2xl transition-all duration-300 ease-in-out border border-white/50 fixed bottom-0 left-0 right-0 w-full rounded-t-3xl max-h-[85vh] md:absolute md:top-4 md:left-4 md:bottom-4 md:right-auto md:w-[390px] lg:w-[450px] 2xl:w-[520px] md:h-auto md:max-h-none md:rounded-2xl"
      :class="[
        isLeftPanelOpen
          ? isMobile ? 'h-[80vh]' : 'translate-x-0'
          : isMobile ? 'h-[140px]' : 'md:-translate-x-[410px] lg:-translate-x-[470px] 2xl:-translate-x-[540px]',
      ]"
    >
      <div @click="isLeftPanelOpen = !isLeftPanelOpen" class="md:hidden w-full h-8 flex items-center justify-center cursor-pointer active:opacity-70">
        <div class="w-12 h-1.5 bg-gray-300 rounded-full"></div>
      </div>

      <button
        @click="isLeftPanelOpen = !isLeftPanelOpen"
        class="hidden md:flex absolute -right-8 top-1/2 -translate-y-1/2 w-8 h-24 bg-slate-900 shadow-[4px_0_20px_rgba(0,0,0,0.2)] rounded-r-2xl items-center justify-center text-white hover:bg-slate-800 transition-all z-10 active:scale-95 group"
      >
        <component :is="isLeftPanelOpen ? ChevronLeft : Menu" class="w-5 h-5 transition-colors group-hover:text-sky-400" />
      </button>

      <div class="flex-1 overflow-y-auto p-6 scrollbar-hide pt-2 md:pt-6 pb-24">
        <div :class="{ 'hidden md:block': !isLeftPanelOpen }" class="mb-4 md:mb-8 transition-all">
          <!-- 커버 이미지 -->
          <div class="relative h-32 md:h-48 rounded-xl overflow-hidden bg-gray-100 group mb-4 shadow-inner">
            <img v-if="thumbnailUrl" :src="thumbnailUrl" class="w-full h-full object-cover" />
            <div v-else class="w-full h-full flex items-center justify-center text-gray-400"><ImageIcon class="w-8 h-8 opacity-50" /></div>
            <div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
              <label class="px-3 py-1.5 bg-white rounded-full text-xs font-black cursor-pointer hover:bg-gray-100 flex items-center gap-1 text-slate-900 shadow-lg">
                <Upload class="w-3 h-3" /> 변경
                <input type="file" class="hidden" accept="image/*" @change="handleImageUpload" />
              </label>
              <button v-if="thumbnailUrl" @click="removeThumbnail" class="px-3 py-1.5 bg-white text-red-500 rounded-full text-xs font-bold hover:bg-red-50">삭제</button>
            </div>
          </div>

          <!-- 제목 및 관리 -->
          <div class="flex items-center gap-2 mb-4">
            <input
              v-model="plan.title"
              placeholder="여행의 제목을 지어주세요"
              class="flex-1 text-2xl md:text-3xl font-black bg-transparent border-none p-0 focus:ring-0 placeholder:font-medium placeholder-slate-300 text-slate-900 min-w-0"
            />
            
            <!-- 접속 중인 사용자 (나를 제외한 다른 사람만 표시) -->
            <div v-if="otherActiveUsers.length > 0" class="flex -space-x-2 mr-2">
              <template v-for="u in otherActiveUsers" :key="u.sessionId">
                <div 
                  class="w-8 h-8 rounded-full border-2 border-white overflow-hidden bg-slate-200 group relative"
                  :title="u.nickname"
                >
                  <img :src="u.profileImage || '/images/no-image-placeholder.png'" class="w-full h-full object-cover" />
                  <div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
                    <span class="text-[8px] text-white font-bold">{{ u.nickname }}</span>
                  </div>
                </div>
              </template>
            </div>

            <button
              @click="handleManageButtonClick"
              :disabled="isNew"
              class="flex-shrink-0 flex items-center gap-2 px-4 py-2.5 bg-slate-900 text-white rounded-xl hover:bg-slate-800 transition-all shadow-lg disabled:opacity-30 group active:scale-95"
            >
              <component :is="isOwner ? UserPlus : Users" class="w-4 h-4 text-sky-400 group-hover:rotate-12 transition-transform" />
              <span class="text-xs font-black uppercase tracking-widest hidden sm:inline">{{ isOwner ? "관리" : "목록" }}</span>
            </button>
          </div>

          <!-- 설명 -->
          <div class="flex items-center justify-center md:block mb-4">
            <textarea
              v-model="plan.description"
              placeholder="이 여행에 대한 간단한 설명을 남겨주세요."
              class="w-full bg-transparent border-none p-0 focus:ring-0 text-slate-600 placeholder-slate-400 resize-none text-center md:text-left text-sm font-medium transition-all duration-200"
              rows="6"
            ></textarea>
          </div>

          <div class="mb-4 w-full"><TagSelector :selected-tags="plan.tags" @update:selectedTags="plan.tags = $event" /></div>

          <div class="flex gap-4 text-sm text-gray-600 bg-gray-50/80 p-3 rounded-lg border border-gray-100 justify-center md:justify-start">
            <div class="flex items-center gap-1"><Calendar class="w-4 h-4 text-blue-500" /><span>{{ plan.days.length }}일</span></div>
            <div class="w-px h-3 bg-gray-300"></div>
            <div class="flex items-center gap-1"><span class="font-bold text-green-600">₩</span><span>{{ calculatedTotalCost.toLocaleString() }}원</span></div>
          </div>
        </div>

        <!-- 일정 목록 -->
        <VueDraggable
          v-model="plan.days"
          item-key="dayNumber"
          handle=".day-handle"
          class="space-y-6 mb-8"
          ghost-class="day-ghost"
          drag-class="day-drag-item"
          @start="handleDragStart"
          @end="handleDayReorder"
        >
          <template #item="{ element: dayPlan, index: dayIndex }">
            <div
              class="bg-white rounded-xl border border-gray-100 shadow-sm p-4 cursor-pointer hover:shadow-md transition-all relative"
              :class="{ 
                'ring-2 ring-blue-500 border-transparent': expandedDayIndex === dayIndex,
                'border-orange-300 shadow-orange-50': getRemoteEditors(`day-${dayIndex}`).length > 0 
              }"
              @click="toggleFocus(dayIndex)"
            >
              <!-- Remote Editors for Day -->
              <div v-if="getRemoteEditors(`day-${dayIndex}`).length > 0" class="absolute -top-2 -right-2 flex -space-x-1 z-10">
                <div 
                  v-for="e in getRemoteEditors(`day-${dayIndex}`)" 
                  :key="e.sender"
                  class="w-6 h-6 rounded-full border-2 border-white overflow-hidden bg-orange-500 shadow-md"
                  :title="`${e.nickname}님이 보고 있음`"
                >
                  <img v-if="e.profileImage" :src="e.profileImage" class="w-full h-full object-cover" />
                  <div v-else class="w-full h-full flex items-center justify-center text-[10px] text-white font-bold">{{ e.nickname?.charAt(0) }}</div>
                </div>
              </div>

              <div class="flex items-center justify-between mb-4 pb-2 border-b border-gray-50 day-handle cursor-grab active:cursor-grabbing">
                <div class="flex items-center gap-3">
                  <span
                    class="w-8 h-8 rounded-lg flex items-center justify-center font-bold text-sm transition-all pointer-events-none"
                    :class="currentFocusIndex === dayIndex ? 'bg-blue-500 text-white shadow-md' : 'bg-blue-100 text-blue-600'"
                  >{{ dayPlan.dayNumber }}</span>
                  <div>
                    <input v-model="dayPlan.title" class="font-bold text-lg bg-transparent border-none p-0 focus:ring-0 w-40 text-gray-800 placeholder-gray-300" placeholder="일정 제목" @click.stop />
                    <input type="date" v-model="dayPlan.date" class="block text-xs font-medium text-gray-400 bg-transparent border-none p-0 focus:ring-0 cursor-pointer" @click.stop />
                  </div>
                </div>
                <button v-if="plan.days.length > 1" @click.stop="deleteDay(dayIndex)" class="text-gray-400 hover:text-red-600 p-1 rounded-md transition-colors"><Trash2 class="w-4 h-4" /></button>
              </div>

              <div v-show="expandedDayIndex === null || expandedDayIndex === dayIndex">
                <VueDraggable v-model="dayPlan.places" group="places" item-key="id" class="space-y-3" ghost-class="ghost" drag-class="drag-item">
                  <template #item="{ element: place, index: placeIdx }">
                    <PlaceBlock 
                      :place="place" 
                      :index="placeIdx" 
                      :editors="getRemoteEditors(`place-${place.id}`)"
                      @delete="() => deletePlace(dayIndex, place.id)" 
                      @edit="openEditModal(place, dayIndex, placeIdx)" 
                      class="mb-3 cursor-pointer" 
                      @click.stop="openEditModal(place, dayIndex, placeIdx)" 
                    />
                  </template>
                </VueDraggable>
                <div v-if="dayPlan.places.length === 0" class="text-center py-4 text-gray-400 text-xs border border-dashed border-gray-200 rounded-lg">장소를 추가해보세요</div>
              </div>

              <div v-show="expandedDayIndex !== null && expandedDayIndex !== dayIndex" class="py-3 px-4 text-center text-gray-600 bg-gray-50 text-sm font-semibold flex items-center justify-center gap-2 rounded-lg mt-2">
                <MapPin class="w-4 h-4 text-blue-500" />
                <span>총 <span class="text-blue-600">{{ dayPlan.places.length }}</span>개 장소</span>
                <ChevronDown class="w-4 h-4 text-gray-400" />
              </div>
            </div>
          </template>
        </VueDraggable>

        <button @click="addDay" class="w-full py-3 border-2 border-dashed border-gray-300 rounded-xl text-gray-400 font-bold hover:border-blue-400 hover:text-blue-500 hover:bg-blue-50 transition-all flex items-center justify-center gap-2"><Plus class="w-5 h-5" /> 일정 추가</button>
      </div>

      <button
        @click="savePlan"
        class="absolute bottom-8 right-8 px-7 py-3 bg-slate-900 text-white rounded-2xl font-black text-base shadow-xl hover:bg-slate-800 hover:-translate-y-1 active:scale-95 transition-all duration-300 group z-20 flex items-center gap-3"
      >
        <div class="bg-white/10 p-1.5 rounded-lg group-hover:rotate-12 transition-transform"><Save class="w-5 h-5 text-sky-400" /></div>
        <span class="tracking-tighter">저장</span>
      </button>
    </div>

    <!-- 우측 검색 패널 -->
    <div class="absolute z-30 flex flex-col gap-3 pointer-events-none w-[90%] left-1/2 -translate-x-1/2 top-4 md:w-auto md:left-auto md:translate-x-0 md:right-4 md:items-end">
      <div class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] 2xl:w-[520px] rounded-xl z-50"><AttractionSearchForm @search="handleSearch" @reset="searchResults = []" /></div>
      <div v-if="searchResults.length > 0 && !isRightPanelOpen" class="pointer-events-auto z-40"><button @click="isRightPanelOpen = true" class="flex items-center gap-2 px-4 py-2 bg-white text-blue-600 font-bold text-sm rounded-full shadow-lg border border-blue-100"><List class="w-4 h-4" />검색 결과 {{ searchResults.length }}건 보기</button></div>
      <transition name="slide-fade">
        <div v-if="searchResults.length > 0 && isRightPanelOpen" class="pointer-events-auto w-full md:w-[360px] lg:w-[440px] bg-white/90 backdrop-blur-md rounded-xl shadow-2xl border border-white/50 flex flex-col max-h-[60vh] z-40">
          <div class="p-4 border-b flex justify-between items-center backdrop-blur-sm sticky top-0 z-10">
            <span class="text-base font-bold text-gray-800">검색 결과 {{ searchResults.length }}건</span>
            <div class="flex gap-2">
              <button @click="isRightPanelOpen = false" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5"><ChevronUp class="w-4 h-4" />접기</button>
              <button @click="isSearchMarkersVisible = !isSearchMarkersVisible" class="px-4 py-2 rounded-lg text-sm font-bold transition-colors flex items-center gap-1.5" :class="isSearchMarkersVisible ? 'bg-blue-50 text-blue-600' : 'bg-gray-100 text-gray-500'"><component :is="isSearchMarkersVisible ? Eye : EyeOff" class="w-4 h-4" />{{ isSearchMarkersVisible ? "핀 숨기기" : "핀 보이기" }}</button>
            </div>
          </div>
          <div class="flex-1 overflow-y-auto p-3 scrollbar-hide space-y-3">
            <div v-for="item in searchResults" :key="item.no" class="flex gap-4 p-3 bg-white rounded-xl border border-gray-100 hover:border-blue-300 hover:shadow-lg transition-all group cursor-pointer items-center" @click="handlePlaceClick(item)">
              <img :src="item.firstImage || '/images/no-image-placeholder.png'" @error="handleImageError" class="w-20 h-20 rounded-lg object-cover shadow-sm" />
              <div class="flex-1 min-w-0 flex flex-col justify-center text-left gap-1"><div class="font-bold text-base text-gray-800 truncate">{{ item.title }}</div><div class="text-sm text-gray-500 truncate">{{ item.addr1 }}</div></div>
              <div class="ml-auto shrink-0 flex items-center gap-1"><button @click.stop="handleQuickAdd(item)" class="w-8 h-8 bg-gray-100 text-gray-700 rounded-full hover:bg-black hover:text-white transition-all flex items-center justify-center shadow-sm"><Zap class="w-4 h-4" /></button><button @click.stop="openAddModal(item)" class="w-10 h-10 bg-blue-50 text-blue-600 rounded-full hover:bg-blue-500 hover:text-white transition-all flex items-center justify-center shadow-sm"><Plus class="w-5 h-5" /></button></div>
            </div>
          </div>
        </div>
      </transition>
    </div>

    <!-- 스크롤 리모컨 -->
    <div class="hidden md:flex absolute bottom-6 left-1/2 -translate-x-1/2 z-50 items-center gap-1 bg-gray-900/90 backdrop-blur-md p-1.5 rounded-full shadow-2xl border border-white/20">
      <button @click="scrollToTop" class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"><ArrowUp class="w-5 h-5" /></button>
      <div class="w-px h-5 bg-white/20"></div>
      <button @click="scrollToBottom" class="w-10 h-10 flex items-center justify-center rounded-full text-white hover:bg-white/20 transition-colors"><ArrowDown class="w-5 h-5" /></button>
    </div>

    <PlaceDetailModal v-if="isDetailModalOpen && targetPlaceForModal" :place="targetPlaceForModal" :days="plan.days" :initial-day-index="targetDayIndex" :is-edit-mode="isEditingMode" @close="isDetailModalOpen = false" @save="handleModalSave" />
    <InviteMemberModal v-if="!isNew" :isOpen="isInviteModalOpen" :planId="planId" :members="members" :my-role="myRole" @close="isInviteModalOpen = false" @member-invited="fetchMembers" @member-removed="fetchMembers" />
    <ConfirmModal :isOpen="confirmState.isOpen" :title="confirmState.title" :message="confirmState.message" :type="confirmState.type" @close="confirmState.isOpen = false" @confirm="handleConfirmAction" />
  </div>
</template>

<style scoped>
.scrollbar-hide::-webkit-scrollbar { display: none; }
.scrollbar-hide { -ms-overflow-style: none; scrollbar-width: none; }
.slide-fade-enter-active, .slide-fade-leave-active { transition: all 0.3s ease; }
.slide-fade-enter-from, .slide-fade-leave-to { opacity: 0; }
.ghost { opacity: 0.4; background: #dbeafe; border: 2px dashed #3b82f6; border-radius: 0.75rem; }
.drag-item { opacity: 1; transform: scale(1.02) rotate(2deg); box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1); z-index: 50; cursor: grabbing; }
.day-ghost { opacity: 0.3; background: #f3f4f6; border: 3px dashed #9ca3af; border-radius: 1rem; min-height: 100px; }
.day-drag-item { opacity: 1; transform: scale(1.01) rotate(1deg); box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25); z-index: 100; cursor: grabbing; }
</style>
