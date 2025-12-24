<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  getTravelPlanDetail,
  forkTravelPlan,
  increaseViewCount,
  toggleLike,
} from "../api/planner";
import {
  ArrowLeft,
  GitFork,
  Heart,
  Eye,
  MapPin,
  Share2,
  Bookmark,
  MessageCircle,
} from "lucide-vue-next";
import CommonMap from "../components/map/CommonMap.vue";
import CommentSection from "../components/planner/CommentSection.vue";
import ConfirmModal from "@/components/ConfirmModal.vue";
import { useNotificationStore } from "@/stores/notification";
import type { Place } from "../types/planner";

const route = useRoute();
const router = useRouter();
const planId = route.params.id as string;
const notificationStore = useNotificationStore();

const commentSectionRef = ref<HTMLElement | null>(null);

// Confirm Modal State
const confirmState = ref({
  isOpen: false,
  title: '',
  message: '',
  type: 'info' as 'info' | 'warning' | 'danger',
  onConfirm: () => {},
});

const openConfirm = (title: string, message: string, type: 'info' | 'warning' | 'danger', callback: () => void) => {
  confirmState.value = { isOpen: true, title, message, type, onConfirm: callback };
};

const handleConfirmAction = () => {
  confirmState.value.onConfirm();
  confirmState.value.isOpen = false;
};

const scrollToComments = () => {
  commentSectionRef.value?.scrollIntoView({ behavior: "smooth" });
};

interface CommunityTravelPlan {
  id: string;
  title: string;
  description: string;
  author: {
    name: string;
    nickname: string; // Add this
    avatar?: string;
  };
  thumbnailUrl?: string;
  days: {
    dayNumber: number;
    date: string;
    places: Place[];
  }[];
  tags: string[];
  // 백엔드 응답이 평탄화되어 옴
  viewCount: number;
  likeCount: number;
  forkCount: number;
  isLiked?: boolean;

  // UI 호환성을 위한 파생 필드 (fetch 시 매핑)
  stats: {
    views: number;
    forks: number;
    likes: number;
    comments: number;
  };
  createdAt: string;
  updatedAt: string;
}
const isLiked = ref(false);
const isBookmarked = ref(false);
const likeCount = ref(0);
const activeTab = ref("places");

// 초기값 null
const plan = ref<CommunityTravelPlan | null>(null);

const fetchDetail = async () => {
  try {
    const { data } = await getTravelPlanDetail(planId);
    // 백엔드 응답 매핑: 평탄화된 필드를 stats 객체로 변환
    const mappedData = {
      ...data,
      stats: {
        views: data.viewCount || 0,
        forks: data.forkCount || 0,
        likes: data.likeCount || 0,
        comments: 0, // 댓글 기능 아직 미구현
      },
      // author 객체 매핑
      author: {
        name: data.authorName || "익명",
        nickname: data.authorNickname || data.authorName || "익명",
        avatar: data.authorProfileImage || "",
      },
    };
    plan.value = mappedData;

    // author 정보가 없을 경우를 대비한 방어 로직 (이중 안전장치)
    if (!plan.value?.author) {
      // @ts-ignore
      plan.value.author = { name: "익명", avatar: "" };
    }

    // 좋아요 상태 반영
    if (data.isLiked !== undefined) {
      isLiked.value = data.isLiked;
      // likeCount는 stats.likes와 별개로 UI 반응성을 위해 관리되지만, 초기값은 DB값과 일치시킴
      likeCount.value = data.likeCount || 0;
    }
  } catch (error) {
    console.error("상세 조회 실패:", error);
    notificationStore.show("오류", "존재하지 않거나 삭제된 여행 계획입니다.", "error");
    router.push("/planner");
  }
};

onMounted(() => {
  fetchDetail();
  // 조회수 증가 호출 (비동기, 결과 기다릴 필요 없음)
  increaseViewCount(planId).catch((err) =>
    console.error("조회수 증가 실패", err)
  );
});

// [Computed] 지도 표시 및 예산 계산을 위한 장소 목록 평탄화 (Flatten)
const allPlaces = computed(() => {
  if (!plan.value) return [];
  return plan.value.days.flatMap((day, index) =>
    day.places.map((place) => ({
      ...place,
      dayIndex: index, // 지도 색상 구분을 위한 dayIndex 추가
    }))
  );
});

const totalBudget = computed(() =>
  allPlaces.value.reduce((sum, place) => sum + (place.cost || 0), 0)
);

const handleLike = async () => {
  if (!plan.value) return;

  // Optimistic UI Update (낙관적 업데이트)
  const previousIsLiked = isLiked.value;
  isLiked.value = !isLiked.value;
  likeCount.value = isLiked.value ? likeCount.value + 1 : likeCount.value - 1;

  try {
    await toggleLike(planId);
    // 성공 시 아무것도 안 함 (이미 UI 업데이트 됨)
  } catch (error) {
    console.error("좋아요 토글 실패", error);
    // 실패 시 롤백
    isLiked.value = previousIsLiked;
    likeCount.value = previousIsLiked
      ? likeCount.value + 1
      : likeCount.value - 1;
    notificationStore.show("알림", "로그인이 필요합니다.", "info");
  }
};

// 날짜 포맷팅 헬퍼 (문자열/배열/NULL 모두 대응)
const formatDate = (dateValue: any, fallbackDate: any = null) => {
  // 값이 없으면 fallback(생성일) 사용, 그래도 없으면 "-"
  const targetDate = dateValue || fallbackDate;
  if (!targetDate) return "-";

  // 1. 배열 형태인 경우 ([2025, 12, 22, ...])
  if (Array.isArray(targetDate)) {
    const [year, month, day] = targetDate;
    return `${year}. ${month}. ${day}.`;
  }

  // 2. 문자열 형태인 경우
  const d = new Date(targetDate);
  if (isNaN(d.getTime())) return "-";
  return d.toLocaleDateString("ko-KR");
};

const handleFork = async () => {
  if (!plan.value) {
    return;
  }

  openConfirm(
    "계획 가져오기",
    "이 여행 계획을 내 보관함으로 복사하시겠습니까?",
    "info",
    async () => {
      try {
        const { data } = await forkTravelPlan(plan.value?.id || "");
        
        // 가져오기 성공 알림
        notificationStore.show("성공", "여행 계획을 성공적으로 가져왔습니다.", "success");

        // 페이지 이동 여부 확인
        setTimeout(() => {
          openConfirm(
            "페이지 이동",
            "편집 페이지로 이동하여 상세 일정을 수정하시겠습니까?",
            "info",
            () => {
              router.push(`/planner/${data.newPlanId}`);
            }
          );
        }, 500); // 토스트를 보여줄 약간의 지연 시간

      } catch (error) {
        console.error("Fork 실패:", error);
        notificationStore.show("알림", "로그인이 필요합니다.", "info");
      }
    }
  );
};

const handleBack = () => {
  router.push("/community");
};

const getPlaceType = (contentTypeId: number) => {
  switch (contentTypeId) {
    case 12:
      return "attraction";
    case 14:
      return "culture";
    case 15:
      return "festival";
    case 25:
      return "course";
    case 28:
      return "sports";
    case 32:
      return "accommodation";
    case 38:
      return "shopping";
    case 39:
      return "restaurant";
    default:
      return "other";
  }
};

const getPlaceTypeInfo = (type: string) => {
  switch (type) {
    case "attraction": // 관광지
      return {
        label: "관광지",
        color: "bg-blue-100 text-blue-700",
      };
    case "culture": // 문화시설
      return {
        label: "문화시설",
        color: "bg-indigo-100 text-indigo-700",
      };
    case "festival": // 행사/공연/축제
      return {
        label: "축제",
        color: "bg-pink-100 text-pink-700",
      };
    case "sports": // 레포츠
      return {
        label: "레포츠",
        color: "bg-green-100 text-green-700",
      };
    case "accommodation": // 숙박
      return {
        label: "숙박",
        color: "bg-purple-100 text-purple-700",
      };
    case "shopping": // 쇼핑
      return {
        label: "쇼핑",
        color: "bg-yellow-100 text-yellow-700",
      };
    case "restaurant": // 음식점
      return {
        label: "음식점",
        color: "bg-orange-100 text-orange-700",
      };
    default:
      return { label: "기타", color: "bg-gray-100 text-gray-700" };
  }
};

const categoryBudgets = computed(() => {
  const categories = [
    "attraction",
    "culture",
    "festival",
    "sports",
    "accommodation",
    "shopping",
    "restaurant",
  ];
  return categories
    .map((type) => {
      const categoryPlaces = allPlaces.value.filter(
        (p) => getPlaceType(p.contentTypeId) === type
      );
      if (categoryPlaces.length === 0) return null;

      const categoryTotal = categoryPlaces.reduce(
        (sum, p) => sum + (p.cost || 0),
        0
      );
      const percentage = ((categoryTotal / totalBudget.value) * 100).toFixed(1);
      const typeInfo = getPlaceTypeInfo(type);

      return {
        type,
        total: categoryTotal,
        percentage,
        count: categoryPlaces.length,
        ...typeInfo,
      };
    })
    .filter((item) => item !== null);
});
</script>

<template>
  <div
    v-if="plan"
    class="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50"
  >
    <div class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 뒤로가기 버튼 -->
      <button
        @click="handleBack"
        class="mb-6 flex items-center gap-2 text-sm font-medium text-gray-600 hover:text-gray-900 hover:bg-purple-50 px-3 py-2 rounded-md transition-colors"
      >
        <ArrowLeft class="w-4 h-4" />
        커뮤니티로 돌아가기
      </button>

      <!-- 헤더 섹션 -->
      <div
        class="relative bg-white rounded-lg shadow-xl overflow-hidden mb-6 border-0"
      >
        <div
          class="absolute top-0 right-0 w-96 h-96 bg-gradient-to-br from-purple-200/20 to-blue-200/20 rounded-full blur-3xl -z-10"
        ></div>

        <!-- 썸네일 이미지 -->
        <div
          class="relative w-full h-80 overflow-hidden bg-gradient-to-br from-blue-50 to-purple-50"
        >
          <!-- Fallback UI -->
          <div class="w-full h-full flex items-center justify-center">
            <span class="text-5xl font-bold text-purple-300">{{
              plan.author.nickname.substring(0, 3)
            }}</span>
          </div>
          <!-- 실제 이미지 -->
          <img
            v-if="plan.thumbnailUrl"
            :src="plan.thumbnailUrl"
            :alt="plan.title"
            class="absolute inset-0 w-full h-full object-cover"
            @error="(e) => { (e.target as HTMLImageElement).style.display = 'none' }"
          />
        </div>

        <div class="p-8">
          <!-- 작성자 정보 -->
          <div class="flex items-center gap-4 mb-4">
            <div
              class="w-16 h-16 rounded-full border-2 border-white shadow-lg overflow-hidden flex-shrink-0"
            >
              <img
                v-if="plan.author.avatar"
                :src="plan.author.avatar"
                :alt="plan.author.name"
                class="w-full h-full object-cover"
              />
              <div
                v-else
                class="w-full h-full bg-gradient-to-br from-blue-500 to-purple-600 text-white flex items-center justify-center font-bold text-lg"
              >
                {{ plan.author.nickname.substring(0, 3) }}
              </div>
            </div>
            <div>
              <div class="flex flex-col gap-1">
                <div class="flex items-center gap-2">
                  <span class="font-semibold text-lg">{{
                    plan.author.name
                  }}</span>
                  <span class="text-gray-300">|</span>
                  <span class="text-sm text-gray-500">
                    {{ formatDate(plan.createdAt) }}
                  </span>
                </div>
                <div class="text-xs text-gray-400">
                  최근 수정: {{ formatDate(plan.updatedAt, plan.createdAt) }}
                </div>
              </div>
            </div>
          </div>

          <!-- 제목 -->
          <h1 class="text-4xl font-bold mb-4">{{ plan.title }}</h1>

          <!-- 설명 -->
          <p class="text-gray-600 text-lg mb-6 leading-relaxed">
            {{ plan.description }}
          </p>

          <!-- 태그 -->
          <div class="flex flex-wrap gap-2 mb-6">
            <span
              v-for="tag in plan.tags"
              :key="tag"
              class="bg-gray-100 text-gray-800 text-sm px-3 py-1 rounded-full"
            >
              {{ tag }}
            </span>
          </div>

          <!-- 통계 -->
          <div class="flex items-center gap-6 mb-6 text-sm text-gray-600">
            <div class="flex items-center gap-2">
              <Eye class="w-4 h-4" />
              <span>{{ plan.stats.views.toLocaleString() }} 조회</span>
            </div>
            <div class="flex items-center gap-2">
              <GitFork class="w-4 h-4" />
              <span>{{ plan.stats.forks }} Fork</span>
            </div>
            <div class="flex items-center gap-2">
              <Heart
                class="w-4 h-4"
                :class="{ 'fill-red-500 text-red-500': isLiked }"
              />
              <span>{{ likeCount }} 좋아요</span>
            </div>
            <div class="flex items-center gap-2">
              <MessageCircle class="w-4 h-4" />
              <span>{{ plan.stats.comments }} 댓글</span>
            </div>
          </div>

          <hr class="my-6 border-gray-100" />

          <!-- 액션 버튼 -->
          <div class="flex flex-wrap gap-3">
            <button
              @click="handleFork"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white hover:from-blue-600 hover:to-purple-700 shadow-lg hover:shadow-xl h-11 px-8 gap-2"
            >
              <GitFork class="w-5 h-5" />
              이 계획 Fork 하기
            </button>
            <button
              @click="handleLike"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border-2 h-11 px-8 gap-2"
              :class="
                isLiked
                  ? 'border-red-300 bg-red-50 text-red-600 hover:bg-red-100'
                  : 'border-gray-200 bg-white hover:border-red-300 hover:bg-red-50'
              "
            >
              <Heart class="w-5 h-5" :class="{ 'fill-red-500': isLiked }" />
              좋아요
            </button>
            <button
              @click="isBookmarked = !isBookmarked"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border-2 h-11 px-8 gap-2"
              :class="
                isBookmarked
                  ? 'border-yellow-300 bg-yellow-50 text-yellow-600 hover:bg-yellow-100'
                  : 'border-gray-200 bg-white hover:border-yellow-300 hover:bg-yellow-50'
              "
            >
              <Bookmark
                class="w-5 h-5"
                :class="{ 'fill-yellow-500': isBookmarked }"
              />
              {{ isBookmarked ? "저장됨" : "저장" }}
            </button>
            <button
              @click="scrollToComments"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border-2 border-gray-200 bg-white hover:border-blue-300 hover:bg-blue-50 h-11 px-8 gap-2"
            >
              <MessageCircle class="w-5 h-5" />
              댓글
            </button>
            <button
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border-2 border-gray-200 bg-white hover:border-blue-300 hover:bg-blue-50 h-11 px-8 gap-2"
            >
              <Share2 class="w-5 h-5" />
              공유
            </button>
          </div>
        </div>
      </div>

      <!-- 탭 섹션 -->
      <div class="w-full">
        <div class="grid w-full grid-cols-3 mb-6 bg-gray-100 p-1 rounded-lg">
          <button
            v-for="tab in ['places', 'map', 'budget']"
            :key="tab"
            @click="activeTab = tab"
            class="py-2.5 text-sm font-medium rounded-md transition-all"
            :class="
              activeTab === tab
                ? 'bg-white text-gray-900 shadow-sm'
                : 'text-gray-500 hover:text-gray-900'
            "
          >
            {{
              tab === "places"
                ? `장소 목록 (${allPlaces.length})`
                : tab === "map"
                ? "지도로 보기"
                : "예산 상세"
            }}
          </button>
        </div>

        <!-- 장소 목록 탭 (Accordion Style) -->
        <div v-if="activeTab === 'places'" class="space-y-6">
          <div
            v-for="(day, dayIndex) in plan.days"
            :key="day.dayNumber"
            class="bg-white rounded-xl shadow-md overflow-hidden border border-gray-100"
          >
            <!-- Day Header -->
            <div
              class="px-6 py-4 bg-gray-50 border-b border-gray-100 flex items-center justify-between"
            >
              <div>
                <h3 class="text-lg font-bold text-gray-900">
                  Day {{ day.dayNumber }}
                </h3>
                <p class="text-sm text-gray-500">{{ day.date }}</p>
              </div>
              <span
                class="text-xs font-medium px-2.5 py-0.5 rounded-full bg-blue-100 text-blue-800"
              >
                {{ day.places.length }}개 장소
              </span>
            </div>

            <!-- Places List -->
            <div class="divide-y divide-gray-100">
              <div
                v-for="(place, index) in day.places"
                :key="place.id"
                class="p-6 hover:bg-gray-50/50 transition-colors"
              >
                <div class="flex items-start gap-4">
                  <!-- 순서 번호 -->
                  <div
                    class="flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center text-white font-bold text-sm shadow-md"
                    :class="
                      dayIndex === 0
                        ? 'bg-red-500'
                        : dayIndex === 1
                        ? 'bg-blue-500'
                        : dayIndex === 2
                        ? 'bg-emerald-500'
                        : 'bg-purple-500'
                    "
                  >
                    <span>{{ index + 1 }}</span>
                  </div>

                  <div class="flex-1 min-w-0">
                    <div class="flex items-start justify-between mb-2">
                      <div>
                        <div class="flex items-center gap-2 mb-1">
                          <h4 class="text-lg font-semibold truncate">
                            {{ place.name }}
                          </h4>
                          <span
                            class="text-[10px] px-1.5 py-0.5 rounded border"
                            :class="
                              getPlaceTypeInfo(
                                getPlaceType(place.contentTypeId)
                              ).color
                            "
                          >
                            {{
                              getPlaceTypeInfo(
                                getPlaceType(place.contentTypeId)
                              ).label
                            }}
                          </span>
                        </div>
                        <div
                          class="flex items-center gap-1 text-gray-500 text-sm"
                        >
                          <MapPin class="w-3.5 h-3.5" />
                          <span class="truncate">{{ place.address }}</span>
                        </div>
                      </div>
                      <div class="text-right flex-shrink-0 ml-4">
                        <div class="text-lg font-bold text-gray-900">
                          ₩{{ (place.cost || 0).toLocaleString() }}
                        </div>
                      </div>
                    </div>

                    <!-- 메모 -->
                    <div
                      v-if="place.memo"
                      class="bg-gray-50 rounded p-3 text-sm text-gray-600 mt-3"
                    >
                      {{ place.memo }}
                    </div>

                    <!-- 태그 -->
                    <div
                      v-if="place.tags && place.tags.length > 0"
                      class="flex flex-wrap gap-1 mt-3"
                    >
                      <span
                        v-for="tag in place.tags"
                        :key="tag"
                        class="text-[10px] px-2 py-0.5 bg-gray-100 text-gray-600 rounded-full"
                      >
                        #{{ tag }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 지도 탭 -->
        <div v-if="activeTab === 'map'">
          <div
            class="bg-white rounded-lg shadow-xl overflow-hidden h-[600px] relative"
          >
            <CommonMap :places="allPlaces" :attractions="[]" />
          </div>
        </div>

        <!-- 예산 탭 -->
        <div v-if="activeTab === 'budget'" class="space-y-4">
          <div
            class="bg-white rounded-lg shadow-xl bg-gradient-to-br from-white to-purple-50/30 p-6"
          >
            <h2 class="text-2xl font-bold mb-4">총 예상 예산</h2>
            <div
              class="text-5xl mb-6 bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent font-bold"
            >
              ₩{{ totalBudget.toLocaleString() }}
            </div>
            <hr class="my-6 border-gray-100" />

            <!-- 카테고리별 예산 -->
            <div class="space-y-6">
              <div v-for="cat in categoryBudgets" :key="cat.type">
                <div class="flex items-center justify-between mb-2">
                  <div class="flex items-center gap-2">
                    <span class="font-semibold">{{ cat.label }}</span>
                    <span class="text-gray-500 text-sm">
                      ({{ cat.count }}개)
                    </span>
                  </div>
                  <div class="text-right">
                    <div class="font-semibold">
                      ₩{{ cat.total.toLocaleString() }}
                    </div>
                    <div class="text-xs text-gray-500">
                      {{ cat.percentage }}%
                    </div>
                  </div>
                </div>
                <div class="w-full bg-gray-200 rounded-full h-2">
                  <div
                    class="bg-gradient-to-r from-blue-500 to-purple-600 h-2 rounded-full transition-all"
                    :style="{ width: `${cat.percentage}%` }"
                  ></div>
                </div>
              </div>
            </div>

            <hr class="my-6 border-gray-100" />

            <!-- 1인당 예산 -->
            <div
              class="bg-gradient-to-br from-blue-50 to-purple-50 rounded-lg p-6"
            >
              <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div class="text-center">
                  <div class="text-sm text-gray-600 mb-1">1인 기준</div>
                  <div class="text-2xl text-blue-600 font-bold">
                    ₩{{ totalBudget.toLocaleString() }}
                  </div>
                </div>
                <div class="text-center">
                  <div class="text-sm text-gray-600 mb-1">2인 기준</div>
                  <div class="text-2xl text-purple-600 font-bold">
                    ₩{{ (totalBudget * 2).toLocaleString() }}
                  </div>
                </div>
                <div class="text-center">
                  <div class="text-sm text-gray-600 mb-1">4인 가족</div>
                  <div class="text-2xl text-pink-600 font-bold">
                    ₩{{ (totalBudget * 4).toLocaleString() }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 댓글 섹션 -->
      <div ref="commentSectionRef" class="mt-12">
        <CommentSection :planId="planId" />
      </div>

      <!-- 하단 Fork 버튼 (고정) -->
      <div class="fixed bottom-8 right-8 z-50">
        <button
          @click="handleFork"
          class="flex items-center gap-2 bg-gradient-to-r from-blue-500 to-purple-600 hover:from-blue-600 hover:to-purple-700 shadow-2xl hover:shadow-3xl transition-all rounded-full px-8 py-4 text-lg text-white font-bold"
        >
          <GitFork class="w-6 h-6" />
          Fork 하기
        </button>
      </div>
    </div>
    <!-- Footer Section -->
    <footer class="h-20 flex items-center justify-center text-gray-400 text-sm">
      &copy; 2024 TripPick. All rights reserved.
    </footer>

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
