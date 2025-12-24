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
import { useUserStore } from "@/stores/user";

const router = useRouter();
const notificationStore = useNotificationStore();
const userStore = useUserStore();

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
  author: string;
  authorNickname: string;
  description: string;
  places: number;
  budget: number;
  duration: string;
  tags: string[];
  likes: number;
  forks: number;
  views: number;
  thumbnailUrl?: string;
  authorAvatar?: string;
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

const calculateDuration = (startDate: string, endDate: string) => {
  if (!startDate || !endDate) return "미정";
  try {
    const start = new Date(startDate);
    const end = new Date(endDate);
    if (isNaN(start.getTime()) || isNaN(end.getTime())) return "미정";
    const diffTime = Math.abs(end.getTime() - start.getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    if (diffDays === 0) return "당일치기";
    return `${diffDays}박 ${diffDays + 1}일`;
  } catch (e) {
    return "미정";
  }
};

const fetchPlans = async () => {
  isLoading.value = true;
  try {
    const response = await getPublicPlans({
      page: currentPage.value,
      size: pageSize,
      keyword: searchQuery.value,
    });

    const pageData = response.data;
    totalPages.value = pageData.totalPageCount;
    totalElements.value = pageData.totalElementCount;

    plans.value = pageData.content.map((item: any) => ({
      id: item.id.toString(),
      title: item.title,
      author: item.author,
      authorNickname: item.authorNickname || item.author,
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
    await new Promise((resolve) => setTimeout(resolve, 500));
    popularTags.value = [
      "제주도", "서울", "부산", "강릉", "경주", "가족여행", "맛집투어", "힐링", "카페", "자연",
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

const handleSearch = () => {
  currentPage.value = 0;
  fetchPlans();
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
        notificationStore.show("알림", "로그인이 필요합니다.", "info");
      }
    }
  );
};

const filteredPlans = computed(() => {
  return plans.value.filter((plan) => {
    const matchesTags =
      selectedTags.value.length === 0 ||
      selectedTags.value.every((tag) => plan.tags.includes(tag));
    return matchesTags;
  });
});
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
    <!-- Header -->
    <div class="text-center mb-16 fade-in-up">
      <span class="inline-block py-1 px-3 rounded-full bg-slate-100 text-slate-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4">
        Community
      </span>
      <h1 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter">
        여행 계획 커뮤니티
      </h1>
      <p class="text-lg text-slate-600 font-medium max-w-2xl mx-auto break-keep leading-relaxed">
        다른 여행자들의 코스를 둘러보고, 나만의 여행을 계획해보세요.
      </p>
    </div>

    <!-- 검색 및 필터 -->
    <div class="mb-12">
      <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-8">
        <div class="relative mb-8">
          <Search class="absolute left-6 top-1/2 -translate-y-1/2 w-6 h-6 text-slate-400" />
          <input
            placeholder="어디로 떠나고 싶으신가요? (예: 제주도, 부산 맛집)"
            v-model="searchQuery"
            @keyup.enter="handleSearch"
            class="w-full pl-16 pr-32 h-16 text-xl bg-slate-50 border border-transparent rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 transition-all placeholder:text-slate-400 font-bold text-slate-900"
          />
          <button
            class="absolute right-3 top-1/2 -translate-y-1/2 flex items-center gap-2 bg-white hover:bg-slate-50 text-slate-700 px-5 py-3 rounded-xl border border-slate-200 shadow-sm transition-all text-sm font-bold"
            @click="showFilters = !showFilters"
          >
            <Filter class="w-4 h-4" />
            필터
          </button>
        </div>

        <div>
          <div class="flex items-center gap-2 mb-4">
            <TrendingUp class="w-4 h-4 text-blue-600" />
            <span class="text-sm font-bold text-slate-700 uppercase tracking-wider">추천 태그</span>
          </div>
          
          <div v-if="isLoadingTags" class="flex gap-3">
            <div v-for="i in 5" :key="i" class="h-9 w-24 bg-slate-100 rounded-full animate-pulse"></div>
          </div>
          
          <div v-else class="flex flex-wrap gap-3">
            <button
              v-for="tag in popularTags"
              :key="tag"
              @click="toggleTag(tag)"
              class="px-5 py-2 rounded-full text-sm font-bold transition-all duration-200"
              :class="
                selectedTags.includes(tag)
                  ? 'bg-slate-900 text-white shadow-md'
                  : 'bg-white text-slate-600 hover:text-slate-900 hover:bg-slate-50 border border-slate-200'
              "
            >
              #{{ tag }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 로딩 상태 -->
    <div v-if="isLoading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
      <div v-for="i in 8" :key="i" class="bg-white h-[450px] rounded-2xl shadow-sm border border-slate-100 animate-pulse"></div>
    </div>

    <!-- 결과 없음 -->
    <div v-else-if="filteredPlans.length === 0" class="text-center py-32 bg-white rounded-3xl border border-dashed border-slate-200">
      <div class="bg-slate-50 w-24 h-24 rounded-full flex items-center justify-center mx-auto mb-6">
        <Search class="w-10 h-10 text-slate-300" />
      </div>
      <h3 class="text-2xl font-black text-slate-900 mb-3 tracking-tight">검색 결과가 없습니다</h3>
      <p class="text-slate-500 font-medium">다른 키워드로 검색해보세요.</p>
    </div>

    <!-- 플랜 리스트 -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
      <div
        v-for="plan in filteredPlans"
        :key="plan.id"
        class="group bg-white rounded-2xl shadow-sm hover:shadow-2xl transition-all duration-300 overflow-hidden border border-slate-100 flex flex-col cursor-pointer hover:-translate-y-1"
        style="backface-visibility: hidden; transform: translateZ(0);"
        @click="handleViewDetail(plan.id)"
      >
        <!-- 썸네일 -->
        <div class="relative h-56 overflow-hidden bg-slate-100 border-b border-slate-100">
          <img
            :src="plan.thumbnailUrl || '/images/default-thumbnail.jpg'"
            :alt="plan.title"
            class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
            @error="(e) => (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=1000&auto=format&fit=crop'"
          />
          <!-- 뱃지 영역 -->
          <div class="absolute top-3 left-3 flex flex-col gap-2">
             <span v-if="userStore.isLoggedIn && plan.author === userStore.currentUser?.username" class="bg-blue-600 text-white text-[10px] font-black px-2.5 py-1 rounded-full uppercase tracking-wider shadow-md">
                My Plan
             </span>
          </div>
          
          <!-- Fork 버튼 (Hover 시 등장) -->
          <div class="absolute inset-0 bg-black/20 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center">
             <button 
                @click.stop="handleForkPlan($event, plan.id)"
                class="bg-white text-slate-900 px-6 py-2.5 rounded-full font-bold shadow-xl flex items-center gap-2 hover:bg-blue-50 transform translate-y-2 group-hover:translate-y-0 transition-all"
            >
                <GitFork class="w-4 h-4" /> 가져오기
            </button>
          </div>
        </div>

        <!-- 컨텐츠 (텍스트 영역) -->
        <div class="p-6 flex flex-col flex-1">
          <!-- 제목 (크게) -->
          <h3 class="text-xl font-black text-slate-900 mb-3 line-clamp-1 group-hover:text-blue-600 transition-colors tracking-tight">
            {{ plan.title }}
          </h3>
          
          <!-- 작성자 -->
          <div class="text-sm text-slate-500 mb-5 flex items-center gap-2 font-medium">
            <div class="w-6 h-6 rounded-full bg-slate-200 overflow-hidden border border-slate-100">
               <img :src="plan.authorAvatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${plan.author}`" class="w-full h-full object-cover" />
            </div>
            by <span class="text-slate-700 font-bold">{{ plan.authorNickname }}</span>
          </div>

          <!-- 설명 -->
          <p class="text-base text-slate-600 line-clamp-2 mb-6 leading-relaxed font-medium">
            {{ plan.description || '여행 설명이 없습니다.' }}
          </p>

          <!-- 태그 -->
          <div class="flex flex-wrap gap-1.5 mb-6">
            <span
              v-for="tag in plan.tags.slice(0, 3)"
              :key="tag"
              class="text-[11px] font-bold text-slate-500 bg-slate-50 px-2.5 py-1 rounded-md border border-slate-100"
            >
              #{{ tag }}
            </span>
          </div>
          
          <!-- 상세 정보 (하단 고정) -->
          <div class="mt-auto">
            <div class="grid grid-cols-3 gap-2 py-4 border-t border-slate-100 mb-2">
              <div class="flex flex-col items-center justify-center text-center gap-1">
                <MapPin class="w-4 h-4 text-slate-400" />
                <span class="text-xs font-black text-slate-700">{{ plan.places }}곳</span>
              </div>
              <div class="flex flex-col items-center justify-center text-center gap-1 border-l border-r border-slate-100">
                <Calendar class="w-4 h-4 text-slate-400" />
                <span class="text-xs font-black text-slate-700">{{ plan.duration }}</span>
              </div>
              <div class="flex flex-col items-center justify-center text-center gap-1">
                <span class="text-sm font-black text-slate-400">₩</span>
                <span class="text-xs font-black text-slate-700">{{ (plan.budget / 10000).toLocaleString() }}만</span>
              </div>
            </div>
            
            <!-- 하단 통계 -->
            <div class="flex items-center justify-between pt-3 border-t border-slate-50 text-xs font-bold text-slate-400">
               <div class="flex items-center gap-1.5 transition-colors" :class="plan.isLiked ? 'text-red-500' : 'text-slate-400'">
                  <Heart class="w-4 h-4" :class="{'fill-current': plan.isLiked}" />
                  <span>{{ plan.likes }}</span>
               </div>
               <div class="flex items-center gap-3">
                  <div class="flex items-center gap-1.5">
                     <GitFork class="w-4 h-4" />
                     <span>{{ plan.forks }}</span>
                  </div>
                  <div class="flex items-center gap-1.5">
                     <Eye class="w-4 h-4" />
                     <span>{{ plan.views }}</span>
                  </div>
               </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <Pagination
      :current-page="currentPage"
      :total-pages="totalPages"
      @page-change="handlePageChange"
    />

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
.fade-in-up {
  animation: fadeInUp 0.8s ease-out forwards;
  opacity: 0;
  transform: translateY(20px);
}
@keyframes fadeInUp {
  to { opacity: 1; transform: translateY(0); }
}
</style>