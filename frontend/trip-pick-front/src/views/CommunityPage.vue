<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import {
  Search,
  GitFork,
  Heart,
  MapPin,
  Calendar,
  Eye,
  Filter,
  X,
  TrendingUp,
  Loader2,
} from "lucide-vue-next";

const router = useRouter();

interface TravelPlan {
  id: string;
  title: string;
  author: string;
  description: string;
  places: number;
  budget: number;
  duration: string;
  tags: string[];
  likes: number;
  forks: number;
  views: number;
  thumbnailUrl?: string;
  locations?: Array<{
    name: string;
    location: string;
    lat: number;
    lng: number;
  }>;
}

const searchQuery = ref("");
const selectedTags = ref<string[]>([]);
const showFilters = ref(false);
const popularTags = ref<string[]>([]);
const isLoadingTags = ref(true);

const mockPlans: TravelPlan[] = [
  {
    id: "1",
    title: "제주도 힐링 3박 4일",
    author: "여행러버",
    description:
      "가족과 함께 떠나는 제주도 여행. 아이들과 함께 즐길 수 있는 코스로 구성했습니다.",
    places: 12,
    budget: 1500000,
    duration: "3박 4일",
    tags: ["제주도", "가족여행", "힐링", "자연"],
    likes: 234,
    forks: 45,
    views: 1230,
    thumbnailUrl:
      "https://images.unsplash.com/photo-1654785189827-70828f7ab80a?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxqZWp1JTIwaXNsYW5kJTIwYmVhY2h8ZW58MXx8fHwxNzYzMzA3ODc1fDA&ixlib=rb-4.1.0&q=80&w=1080&utm_source=figma&utm_medium=referral",
    locations: [
      {
        name: "성산일출봉",
        location: "제주특별자치도 서귀포시",
        lat: 33.4587,
        lng: 126.9426,
      },
      {
        name: "한라산",
        location: "제주특별자치도",
        lat: 33.3616,
        lng: 126.5289,
      },
      {
        name: "우도",
        location: "제주특별자치도 제주시",
        lat: 33.5012,
        lng: 126.9549,
      },
    ],
  },
  {
    id: "2",
    title: "부산 맛집 투어 2박 3일",
    author: "푸디맨",
    description:
      "부산 현지인 추천 맛집과 카페를 중심으로 구성한 미식 여행 코스입니다.",
    places: 15,
    budget: 800000,
    duration: "2박 3일",
    tags: ["부산", "맛집", "카페", "미식"],
    likes: 567,
    forks: 89,
    views: 2340,
    thumbnailUrl:
      "https://images.unsplash.com/photo-1701951710448-4a9f9a4fb271?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxidXNhbiUyMGZvb2QlMjBzdHJlZXR8ZW58MXx8fHwxNzYzMzA3ODc2fDA&ixlib=rb-4.1.0&q=80&w=1080&utm_source=figma&utm_medium=referral",
    locations: [
      {
        name: "해운대 해수욕장",
        location: "부산광역시 해운대구",
        lat: 35.1587,
        lng: 129.1603,
      },
      {
        name: "광안리 해수욕장",
        location: "부산광역시 수영구",
        lat: 35.1532,
        lng: 129.1189,
      },
      {
        name: "감천문화마을",
        location: "부산광역시 사하구",
        lat: 35.0976,
        lng: 129.0104,
      },
    ],
  },
  {
    id: "3",
    title: "서울 야경 데이트 코스",
    author: "로맨틱가이",
    description:
      "연인과 함께하는 서울 야경 명소 투어. 분위기 좋은 루프탑과 야경 스팟 포함.",
    places: 8,
    budget: 300000,
    duration: "1박 2일",
    tags: ["서울", "데이트", "야경", "로맨틱"],
    likes: 892,
    forks: 156,
    views: 3450,
    thumbnailUrl:
      "https://images.unsplash.com/photo-1648085689183-4eeaacdaa710?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxzZW91bCUyMG5pZ2h0JTIwY2l0eXxlbnwxfHx8fDE3NjMyNTYxMzN8MA&ixlib=rb-4.1.0&q=80&w=1080&utm_source=figma&utm_medium=referral",
    locations: [
      {
        name: "남산타워",
        location: "서울특별시 용산구",
        lat: 37.5512,
        lng: 126.9882,
      },
      {
        name: "한강공원",
        location: "서울특별시 영등포구",
        lat: 37.5294,
        lng: 126.9368,
      },
      {
        name: "북악스카이웨이",
        location: "서울특별시 종로구",
        lat: 37.6015,
        lng: 126.9816,
      },
    ],
  },
  {
    id: "4",
    title: "경주 역사 탐방 여행",
    author: "히스토리안",
    description:
      "천년 고도 경주의 역사 유적지를 둘러보는 문화 여행 코스입니다.",
    places: 10,
    budget: 600000,
    duration: "2박 3일",
    tags: ["경주", "역사", "문화", "유적"],
    likes: 345,
    forks: 67,
    views: 1890,
    thumbnailUrl:
      "https://images.unsplash.com/photo-1572608957298-845202fad05d?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxneWVvbmdqdSUyMHRlbXBsZSUyMGtvcmVhfGVufDF8fHx8MTc2MzM1NDk1MXww&ixlib=rb-4.1.0&q=80&w=1080&utm_source=figma&utm_medium=referral",
    locations: [
      {
        name: "불국사",
        location: "경상북도 경주시",
        lat: 35.7898,
        lng: 129.332,
      },
      {
        name: "석굴암",
        location: "경상북도 경주시",
        lat: 35.7948,
        lng: 129.3471,
      },
      {
        name: "첨성대",
        location: "경상북도 경주시",
        lat: 35.8347,
        lng: 129.2194,
      },
    ],
  },
  {
    id: "5",
    title: "강릉 바다 여행",
    author: "바다사랑",
    description: "동해안 최고의 해변을 누비는 여유로운 여행",
    places: 7,
    budget: 500000,
    duration: "2박 3일",
    tags: ["강릉", "바다", "힐링", "카페"],
    likes: 456,
    forks: 78,
    views: 1560,
    thumbnailUrl:
      "https://images.unsplash.com/photo-1669303215070-151cc2e5887e?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxnYW5nbmV1bmclMjBiZWFjaCUyMGtvcmVhfGVufDF8fHx8MTc2MzM1NDk1Mnww&ixlib=rb-4.1.0&q=80&w=1080&utm_source=figma&utm_medium=referral",
    locations: [
      {
        name: "경포대",
        location: "강원도 강릉시",
        lat: 37.7958,
        lng: 128.8964,
      },
      {
        name: "주문진항",
        location: "강원도 강릉시",
        lat: 37.9033,
        lng: 128.8189,
      },
    ],
  },
];

const fetchPopularTags = async () => {
  isLoadingTags.value = true;
  try {
    // Mock API call
    await new Promise((resolve) => setTimeout(resolve, 500));
    popularTags.value = [
      "제주도",
      "서울",
      "부산",
      "강릉",
      "경주",
      "가족여행",
      "맛집투어",
      "힐링",
      "카페",
      "자연",
    ];
  } catch (error) {
    console.error("인기 태그 로드 실패:", error);
  } finally {
    isLoadingTags.value = false;
  }
};

onMounted(() => {
  fetchPopularTags();
});

const toggleTag = (tag: string) => {
  if (selectedTags.value.includes(tag)) {
    selectedTags.value = selectedTags.value.filter((t) => t !== tag);
  } else {
    selectedTags.value = [...selectedTags.value, tag];
  }
};

const clearAllTags = () => {
  selectedTags.value = [];
};

const handleViewDetail = (planId: string) => {
  router.push(`/community/${planId}`);
};

const handleForkPlan = (e: Event, planId: string) => {
  e.stopPropagation();
  router.push(`/planner/${planId}/fork`); // Assuming fork route or logic
};

// Filtered plans logic could be added here
const filteredPlans = computed(() => {
  return mockPlans.filter((plan) => {
    const matchesSearch =
      plan.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      plan.description.toLowerCase().includes(searchQuery.value.toLowerCase());
    const matchesTags =
      selectedTags.value.length === 0 ||
      selectedTags.value.every((tag) => plan.tags.includes(tag));
    return matchesSearch && matchesTags;
  });
});
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Header -->
    <div class="mb-8">
      <h1 class="text-3xl mb-2 font-bold">여행 계획 커뮤니티</h1>
      <p class="text-gray-600">
        다른 여행자들의 계획을 둘러보고 Fork하여 나만의 여행을 만들어보세요
      </p>
    </div>

    <!-- 개선된 검색 및 필터 영역 -->
    <div
      class="border-0 shadow-lg mb-6 overflow-hidden bg-gradient-to-br from-white via-blue-50/20 to-purple-50/20 rounded-lg"
    >
      <div class="p-6">
        <!-- 검색바 -->
        <div class="relative mb-4">
          <Search
            class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400"
          />
          <input
            placeholder="어디로 떠나고 싶으신가요? (예: 제주도, 부산 맛집, 가족여행)"
            v-model="searchQuery"
            class="w-full pl-12 pr-24 h-14 text-base border-2 border-gray-200 rounded-lg focus:outline-none focus:border-purple-400 transition-all"
          />
          <button
            class="absolute right-2 top-1/2 -translate-y-1/2 flex items-center gap-2 hover:bg-purple-50 hover:text-purple-600 px-3 py-1.5 rounded-md transition-colors text-sm font-medium text-gray-600"
            @click="showFilters = !showFilters"
          >
            <Filter class="w-4 h-4" />
            필터
          </button>
        </div>

        <!-- 인기 태그 (추천 검색어) -->
        <div>
          <div class="flex items-center gap-2 mb-3">
            <TrendingUp class="w-4 h-4 text-purple-600" />
            <span class="text-sm text-gray-600">인기 검색어</span>
          </div>
          <div class="flex flex-wrap gap-2">
            <div
              v-if="isLoadingTags"
              class="bg-gray-200 text-gray-500 px-2.5 py-0.5 rounded-full text-xs font-semibold"
            >
              <Loader2 class="w-4 h-4 animate-spin" />
            </div>
            <div
              v-else
              v-for="tag in popularTags"
              :key="tag"
              @click="toggleTag(tag)"
              :class="[
                'cursor-pointer transition-all hover:scale-105 px-2.5 py-0.5 rounded-full text-xs font-semibold border',
                selectedTags.includes(tag)
                  ? 'bg-gradient-to-r from-blue-500 to-purple-600 text-white border-transparent'
                  : 'bg-white text-gray-800 border-gray-200 hover:border-purple-400 hover:bg-purple-50',
              ]"
            >
              {{ tag }}
            </div>
          </div>

          <!-- 선택된 태그 -->
          <div
            v-if="selectedTags.length > 0"
            class="mt-4 pt-4 border-t border-gray-200"
          >
            <div class="flex items-center justify-between mb-2">
              <span class="text-sm text-gray-600">
                선택된 태그 ({ selectedTags.length })
              </span>
              <button
                @click="clearAllTags"
                class="flex items-center h-6 text-xs hover:text-red-600 hover:bg-red-50 px-2 rounded transition-colors"
              >
                <X class="w-3 h-3 mr-1" />
                전체 삭제
              </button>
            </div>
            <div class="flex flex-wrap gap-2">
              <div
                v-for="tag in selectedTags"
                :key="tag"
                @click="toggleTag(tag)"
                class="flex items-center gap-1 bg-gradient-to-r from-blue-500 to-purple-600 text-white cursor-pointer hover:opacity-80 px-2.5 py-0.5 rounded-full text-xs font-semibold"
              >
                {{ tag }}
                <X class="w-3 h-3" />
              </div>
            </div>
          </div>
        </div>

        <!-- 추가 필터 (토글) -->
        <div
          v-if="showFilters"
          class="mt-4 pt-4 border-t border-gray-200 animate-in fade-in slide-in-from-top-2 duration-300"
        >
          <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label class="text-sm text-gray-600 mb-2 block">일정</label>
              <select
                class="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-purple-400"
              >
                <option>전체</option>
                <option>당일치기</option>
                <option>1박2일</option>
                <option>2박3일</option>
                <option>3박 이상</option>
              </select>
            </div>
            <div>
              <label class="text-sm text-gray-600 mb-2 block">예산</label>
              <select
                class="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-purple-400"
              >
                <option>전체</option>
                <option>~30만원</option>
                <option>30~50만원</option>
                <option>50~100만원</option>
                <option>100만원 이상</option>
              </select>
            </div>
            <div>
              <label class="text-sm text-gray-600 mb-2 block">정렬</label>
              <select
                class="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-purple-400"
              >
                <option>인기순</option>
                <option>최신순</option>
                <option>좋아요순</option>
                <option>Fork순</option>
              </select>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 검색 결과 -->
    <div
      class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4"
    >
      <div
        v-for="plan in filteredPlans"
        :key="plan.id"
        class="group bg-white rounded-lg shadow-md hover:shadow-xl transition-all hover:-translate-y-1 cursor-pointer overflow-hidden border border-gray-100"
        @click="handleViewDetail(plan.id)"
      >
        <!-- Thumbnail Image -->
        <div
          v-if="plan.thumbnailUrl"
          class="relative w-full h-40 overflow-hidden"
        >
          <img
            :src="plan.thumbnailUrl"
            :alt="plan.title"
            class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-300"
            @error="(e) => (e.target as HTMLImageElement).src = 'https://via.placeholder.com/400x300?text=No+Image'"
          />
          <div class="absolute top-2 right-2">
            <button
              class="flex items-center gap-1 bg-white/90 backdrop-blur-sm hover:bg-white hover:text-purple-600 border border-gray-200 hover:border-purple-300 transition-all px-2 py-1 rounded text-xs font-medium shadow-sm"
              @click="(e) => handleForkPlan(e, plan.id)"
            >
              <GitFork class="w-3 h-3" />
              Fork
            </button>
          </div>
        </div>

        <div class="p-4 pb-3">
          <h3 class="text-base font-semibold line-clamp-1 mb-1">
            {{ plan.title }}
          </h3>
          <p class="text-xs text-gray-500 mb-3">by {{ plan.author }}</p>

          <p class="text-sm text-gray-600 line-clamp-2 mb-3 h-10">
            {{ plan.description }}
          </p>

          <div class="flex flex-wrap gap-1 mb-3">
            <span
              v-for="tag in plan.tags.slice(0, 3)"
              :key="tag"
              class="bg-gray-100 text-gray-800 text-xs px-2 py-0.5 rounded-full"
            >
              {{ tag }}
            </span>
          </div>

          <div
            class="grid grid-cols-3 gap-2 pt-3 border-t border-gray-100 text-xs"
          >
            <div class="flex flex-col items-center gap-1 text-gray-600">
              <MapPin class="w-3 h-3" />
              <span>{{ plan.places }}곳</span>
            </div>
            <div class="flex flex-col items-center gap-1 text-gray-600">
              <Calendar class="w-3 h-3" />
              <span>{{ plan.duration }}</span>
            </div>
            <div class="flex flex-col items-center gap-1 text-gray-600">
              <span class="text-sm font-semibold">₩</span>
              <span>{{ (plan.budget / 10000).toFixed(0) }}만</span>
            </div>
          </div>

          <div
            class="flex items-center justify-between pt-2 mt-2 text-xs text-gray-500"
          >
            <div class="flex items-center gap-1">
              <Heart class="w-3 h-3" />
              <span>{{ plan.likes }}</span>
            </div>
            <div class="flex items-center gap-1">
              <GitFork class="w-3 h-3" />
              <span>{{ plan.forks }}</span>
            </div>
            <div class="flex items-center gap-1">
              <Eye class="w-3 h-3" />
              <span>{{ plan.views }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
