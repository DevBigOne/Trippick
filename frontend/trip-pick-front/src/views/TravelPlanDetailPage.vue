<script setup lang="ts">
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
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
import type { Place } from "../types/planner";

const route = useRoute();
const router = useRouter();
const planId = route.params.id as string;

interface CommunityTravelPlan {
  id: string;
  title: string;
  description: string;
  author: {
    name: string;
    avatar?: string;
  };
  thumbnailUrl?: string;
  days: {
    dayNumber: number;
    date: string;
    places: Place[];
  }[];
  tags: string[];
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

// Mock 데이터
const plan = ref<CommunityTravelPlan>({
  id: planId,
  title: "제주도 힐링 3박 4일 완벽 코스 🌴",
  description:
    "제주도의 숨은 명소와 유명 관광지를 모두 경험할 수 있는 완벽한 여행 코스입니다. 가족, 연인, 친구와 함께 즐기기 좋은 일정으로 구성했어요!",
  author: {
    name: "여행러버",
    avatar: "https://api.dicebear.com/7.x/avataaars/svg?seed=traveler",
  },
  thumbnailUrl:
    "https://images.unsplash.com/photo-1654785189827-70828f7ab80a?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxqZWp1JTIwaXNsYW5kJTIwYmVhY2h8ZW58MXx8fHwxNzYzMzA3ODc1fDA&ixlib=rb-4.1.0&q=80&w=1080",
  days: [
    {
      dayNumber: 1,
      date: "2025-11-20",
      places: [
        {
          id: "1",
          name: "성산일출봉",
          contentId: "1",
          contentTypeId: 12,
          address: "제주특별자치도 서귀포시 성산읍",
          cost: 5000,
          memo: "일출 시간에 맞춰 방문하면 최고! 약 30분 소요",
          tags: ["유네스코", "일출", "트레킹"],
          latitude: 33.4589,
          longitude: 126.9425,
        },
        {
          id: "2",
          name: "섭지코지",
          contentId: "2",
          contentTypeId: 12,
          address: "제주특별자치도 서귀포시 성산읍 고성리",
          cost: 0,
          memo: "드라마 촬영지로 유명. 산책하기 좋음",
          tags: ["해안", "산책", "포토스팟"],
          latitude: 33.4249,
          longitude: 126.9298,
        },
      ],
    },
    {
      dayNumber: 2,
      date: "2025-11-21",
      places: [
        {
          id: "3",
          name: "협재 해수욕장",
          contentId: "3",
          contentTypeId: 12,
          address: "제주특별자치도 제주시 한림읍",
          cost: 0,
          memo: "에메랄드빛 바다와 고운 모래. 여름철 물놀이 최고!",
          tags: ["해변", "물놀이", "포토스팟"],
          latitude: 33.4007,
          longitude: 126.2363,
        },
        {
          id: "4",
          name: "맛나식당",
          contentId: "4",
          contentTypeId: 39,
          address: "제주특별자치도 서귀포시 성산읍",
          cost: 35000,
          memo: "현지인 추천 맛집! 갈치조림, 고등어조림 전문",
          tags: ["한식", "맛집", "점심"],
          latitude: 33.4562,
          longitude: 126.8321,
        },
      ],
    },
    {
      dayNumber: 3,
      date: "2025-11-22",
      places: [
        {
          id: "5",
          name: "한라산 등반",
          contentId: "5",
          contentTypeId: 12,
          address: "제주특별자치도 제주시 해안동",
          cost: 0,
          memo: "백록담 코스 약 5시간. 사전 예약 필수!",
          tags: ["등산", "자연", "체험"],
          latitude: 33.3617,
          longitude: 126.5292,
        },
        {
          id: "6",
          name: "제주 그랜드 호텔",
          contentId: "126081",
          contentTypeId: 32,
          address: "제주특별자치도 제주시 노형동",
          cost: 450000,
          memo: "3박 기준. 오션뷰 객실. 조식 포함",
          tags: ["호텔", "오션뷰", "조식포함"],
          latitude: 33.489,
          longitude: 126.4983,
        },
      ],
    },
  ],
  tags: ["제주도", "가족여행", "힐링", "3박4일", "자연", "맛집"],
  stats: {
    views: 1234,
    forks: 89,
    likes: 256,
    comments: 42,
  },
  createdAt: "2025-11-10",
  updatedAt: "2025-11-15",
});

// [Computed] Flattened places for Map and Budget
const allPlaces = computed(() => {
  return plan.value.days.flatMap((day, index) =>
    day.places.map((place) => ({
      ...place,
      dayIndex: index, // Add dayIndex for map coloring
    }))
  );
});

const totalBudget = computed(() =>
  allPlaces.value.reduce((sum, place) => sum + (place.cost || 0), 0)
);

const handleLike = () => {
  isLiked.value = !isLiked.value;
  likeCount.value = isLiked.value ? likeCount.value + 1 : likeCount.value - 1;
};

const handleFork = () => {
  router.push(`/planner/${plan.value.id}/fork`);
};

const handleBack = () => {
  router.push("/community");
};

const getPlaceType = (contentTypeId: number) => {
  if (contentTypeId === 12) return "attraction";
  if (contentTypeId === 39) return "restaurant";
  if (contentTypeId === 32) return "accommodation";
  if (contentTypeId === 28) return "activity";
  return "other";
};

const getPlaceTypeInfo = (type: string) => {
  switch (type) {
    case "attraction":
      return {
        label: "관광지",
        color: "bg-blue-100 text-blue-700",
        icon: "🏖️",
      };
    case "restaurant":
      return {
        label: "맛집",
        color: "bg-orange-100 text-orange-700",
        icon: "🍽️",
      };
    case "accommodation":
      return {
        label: "숙소",
        color: "bg-purple-100 text-purple-700",
        icon: "🏨",
      };
    case "activity":
      return {
        label: "액티비티",
        color: "bg-green-100 text-green-700",
        icon: "⚡",
      };
    default:
      return { label: "기타", color: "bg-gray-100 text-gray-700", icon: "📍" };
  }
};



const categoryBudgets = computed(() => {
  const categories = ["attraction", "restaurant", "accommodation", "activity"];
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
        <div v-if="plan.thumbnailUrl" class="w-full h-80 overflow-hidden">
          <img
            :src="plan.thumbnailUrl"
            :alt="plan.title"
            class="w-full h-full object-cover"
            @error="(e) => (e.target as HTMLImageElement).src = 'https://via.placeholder.com/800x400?text=No+Image'"
          />
        </div>

        <div class="p-8">
          <!-- 작성자 정보 -->
          <div class="flex items-center gap-3 mb-4">
            <div
              class="w-12 h-12 rounded-full border-2 border-white shadow-lg overflow-hidden"
            >
              <img
                :src="plan.author.avatar"
                :alt="plan.author.name"
                class="w-full h-full object-cover"
              />
            </div>
            <div>
              <div class="flex items-center gap-2">
                <span class="font-semibold">{{ plan.author.name }}</span>
                <span class="text-gray-400">•</span>
                <span class="text-sm text-gray-500">
                  {{ new Date(plan.createdAt).toLocaleDateString("ko-KR") }}
                </span>
              </div>
              <div class="text-xs text-gray-500">
                최근 수정:
                {{ new Date(plan.updatedAt).toLocaleDateString("ko-KR") }}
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
              <span>{{ plan.stats.likes + likeCount }} 좋아요</span>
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
            <div class="px-6 py-4 bg-gray-50 border-b border-gray-100 flex items-center justify-between">
              <div>
                <h3 class="text-lg font-bold text-gray-900">
                  Day {{ day.dayNumber }}
                </h3>
                <p class="text-sm text-gray-500">{{ day.date }}</p>
              </div>
              <span class="text-xs font-medium px-2.5 py-0.5 rounded-full bg-blue-100 text-blue-800">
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
                    :class="dayIndex === 0 ? 'bg-red-500' : dayIndex === 1 ? 'bg-blue-500' : dayIndex === 2 ? 'bg-emerald-500' : 'bg-purple-500'"
                  >
                    <span>{{ index + 1 }}</span>
                  </div>

                  <div class="flex-1 min-w-0">
                    <div class="flex items-start justify-between mb-2">
                      <div>
                        <div class="flex items-center gap-2 mb-1">
                          <h4 class="text-lg font-semibold truncate">{{ place.name }}</h4>
                          <span
                            class="text-[10px] px-1.5 py-0.5 rounded border"
                            :class="
                              getPlaceTypeInfo(getPlaceType(place.contentTypeId)).color
                            "
                          >
                            {{
                              getPlaceTypeInfo(getPlaceType(place.contentTypeId)).label
                            }}
                          </span>
                        </div>
                        <div class="flex items-center gap-1 text-gray-500 text-sm">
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
                    <div v-if="place.memo" class="bg-gray-50 rounded p-3 text-sm text-gray-600 mt-3">
                      {{ place.memo }}
                    </div>

                    <!-- 태그 -->
                    <div v-if="place.tags.length > 0" class="flex flex-wrap gap-1 mt-3">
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
          <div class="bg-white rounded-lg shadow-xl overflow-hidden h-[600px] relative">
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
                    <span class="text-2xl">{{ cat.icon }}</span>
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
  </div>
</template>
