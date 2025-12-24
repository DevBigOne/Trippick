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
import { getPublicPlans, forkTravelPlan } from "@/api/planner";
import Pagination from "@/components/common/Pagination.vue";
import ConfirmModal from "@/components/ConfirmModal.vue";
import { useNotificationStore } from "@/stores/notification";

const router = useRouter();
const notificationStore = useNotificationStore();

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

interface TravelPlan {
  id: string;
  title: string;
  author: string; // This is actually username
  authorNickname: string; // Add this
  description: string;
  places: number;
  budget: number;
  duration: string;
  tags: string[];
  likes: number;
  forks: number;
  views: number;
  thumbnailUrl?: string;
  authorAvatar?: string; // Add this, already exists in mapping
}

const searchQuery = ref("");
const selectedTags = ref<string[]>([]);
const showFilters = ref(false);
const popularTags = ref<string[]>([]);
const isLoadingTags = ref(true);

const plans = ref<TravelPlan[]>([]);
const isLoading = ref(false);

const currentPage = ref(0);
const pageSize = 16;
const totalPages = ref(0);
const totalElements = ref(0);

// 날짜 차이로 기간 계산 (예: 2박 3일)
const calculateDuration = (startDate: string, endDate: string) => {
  if (!startDate || !endDate) return "미정";
  const start = new Date(startDate);
  const end = new Date(endDate);
  const diffTime = Math.abs(end.getTime() - start.getTime());
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  if (diffDays === 0) return "당일치기";
  return `${diffDays}박 ${diffDays + 1}일`;
};

const fetchPlans = async () => {
  isLoading.value = true;
  try {
    const response = await getPublicPlans({
      page: currentPage.value,
      size: pageSize,
      keyword: searchQuery.value,
    });

    // PageResponse 처리
    const pageData = response.data;
    totalPages.value = pageData.totalPageCount;
    totalElements.value = pageData.totalElementCount;

    // 백엔드 DTO를 프론트엔드 인터페이스로 매핑
    // 백엔드 응답 예시: { content: [], ... }
    plans.value = pageData.content.map((item: any) => ({
      id: item.id.toString(),
      title: item.title,
      author: item.author,
      authorNickname: item.authorNickname || item.author, // 닉네임 추가
      authorAvatar: item.authorProfileImage || "",
      description: item.description || "설명 없음",
      places: item.placeCount || 0,
      budget: item.totalCost || 0,
      duration: calculateDuration(item.startDate, item.endDate),
      tags: item.tags || [],
      likes: item.likeCount || 0,
      forks: item.forkCount || 0,
      views: item.viewCount || 0,
      thumbnailUrl: item.thumbnailUrl,
    }));
  } catch (error) {
    console.error("여행 계획 목록 로드 실패:", error);
  } finally {
    isLoading.value = false;
  }
};

const fetchPopularTags = async () => {
  isLoadingTags.value = true;
  try {
    // API 호출 (가상)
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
  fetchPlans();
  fetchPopularTags();
});

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchPlans();
  window.scrollTo({ top: 0, behavior: "smooth" });
};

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
  router.push(`/plans/${planId}`);
};

const handleForkPlan = async (e: Event, planId: string) => {
  e.stopPropagation();

  openConfirm(
    "계획 가져오기",
    "이 여행 계획을 내 보관함으로 복사하시겠습니까?",
    "info",
    async () => {
      try {
        const { data } = await forkTravelPlan(planId);
        notificationStore.show("성공", "여행 계획을 성공적으로 가져왔습니다.", "success");

        setTimeout(() => {
          openConfirm(
            "페이지 이동",
            "편집 페이지로 이동하여 상세 일정을 수정하시겠습니까?",
            "info",
            () => {
              router.push(`/planner/${data.newPlanId}`);
            }
          );
        }, 500);
      } catch (error) {
        console.error("Fork 실패:", error);
        notificationStore.show("알림", "로그인이 필요합니다.", "info");
      }
    }
  );
};

// 필터링 로직
const filteredPlans = computed(() => {
  return plans.value.filter((plan) => {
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
    <div v-if="isLoading" class="flex justify-center p-10">
      <Loader2 class="w-8 h-8 animate-spin text-purple-600" />
    </div>

    <div
      v-else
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
          class="relative w-full h-40 overflow-hidden bg-gradient-to-br from-blue-50 to-purple-50"
        >
          <!-- Fallback UI (항상 배경에 렌더링) -->
          <div class="w-full h-full flex items-center justify-center">
            <span class="text-3xl font-bold text-purple-300">{{
              plan.authorNickname.substring(0, 3)
            }}</span>
          </div>

          <!-- 실제 이미지 (Fallback 위에 겹쳐짐) -->
          <img
            v-if="plan.thumbnailUrl"
            :src="plan.thumbnailUrl"
            :alt="plan.title"
            class="absolute inset-0 w-full h-full object-cover group-hover:scale-110 transition-transform duration-300"
            @error="(e) => { (e.target as HTMLImageElement).style.display = 'none' }"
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

    <!-- Pagination -->
    <Pagination
      :current-page="currentPage"
      :total-pages="totalPages"
      @page-change="handlePageChange"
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
