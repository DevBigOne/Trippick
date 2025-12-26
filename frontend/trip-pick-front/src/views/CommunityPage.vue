<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Search,
  GitFork,
  Heart,
  MapPin,
  Calendar,
  Eye,
  TrendingUp,
  ChevronDown,
  Check,
  ArrowUp,
} from "lucide-vue-next";
import { getPublicPlans, forkTravelPlan, getPopularTags } from "@/api/planner";
import Pagination from "@/components/common/Pagination.vue";
import ConfirmModal from "@/components/ConfirmModal.vue";
import { useNotificationStore } from "@/stores/notification";
import { useUserStore } from "@/stores/user";
import { useClickOutside } from "@/composables/useClickOutside";

const route = useRoute();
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

// 정렬 드롭다운 상태
const isSortOpen = ref(false);
const sortRef = ref<HTMLElement | null>(null);
useClickOutside(sortRef, () => {
  isSortOpen.value = false;
});

const sortOptions = [
  { label: "최신순", value: "latest" },
  { label: "인기순", value: "likes" },
  { label: "가나다순", value: "alphabetical" },
];

const currentSortLabel = computed(() => {
  return sortOptions.find(opt => opt.value === sortBy.value)?.label || "최신순";
});

const selectSort = (val: string) => {
  sortBy.value = val;
  isSortOpen.value = false;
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
  isLiked?: boolean;
}

const searchQuery = ref("");
const sortBy = ref("latest"); // 'latest' | 'likes' | 'alphabetical'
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
      sort: sortBy.value,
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
      isLiked: item.isLiked || false,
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
    const response = await getPopularTags();
    popularTags.value = response.data;
  } catch (error) {
    console.error("인기 태그 로드 실패:", error);
  } finally {
    isLoadingTags.value = false;
  }
};

// Scroll to Top Logic
const showScrollTop = ref(false);
const checkScroll = () => {
  showScrollTop.value = window.scrollY > 500;
};
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

onMounted(() => {
  // URL 쿼리 파라미터에 tag가 있는지 확인
  if (route.query.tag) {
    searchQuery.value = route.query.tag as string;
  }
  
  fetchPlans();
  fetchPopularTags();
  window.addEventListener("scroll", checkScroll);
});

onUnmounted(() => {
  window.removeEventListener("scroll", checkScroll);
});

watch(sortBy, () => {
  currentPage.value = 0;
  fetchPlans();
});

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchPlans();
  // 자동 스크롤 제거
};

const handleSearch = () => {
  currentPage.value = 0;
  fetchPlans();
};

const toggleTag = (tag: string) => {
  if (searchQuery.value === tag) {
    searchQuery.value = "";
  } else {
    searchQuery.value = tag;
  }
  currentPage.value = 0;
  fetchPlans();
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

const filteredPlans = computed(() => plans.value);
</script>

<template>
  <div class="max-w-[1600px] mx-auto px-6 sm:px-10 lg:px-16 py-16">
    <!-- Header -->
    <div class="text-center mb-16 fade-in-up no-select">
      <span class="inline-block py-1 px-3 rounded-full bg-slate-100 text-slate-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4">
        Community
      </span>
      <h1 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter no-select">
        여행 계획 커뮤니티
      </h1>
      <p class="text-lg text-slate-600 font-medium max-w-2xl mx-auto break-keep leading-relaxed no-select">
        다른 여행자들의 코스를 둘러보고, 나만의 여행을 계획해보세요.
      </p>
    </div>

    <!-- 검색 및 정렬 영역 -->
    <div class="mb-12">
      <div class="bg-white rounded-3xl shadow-sm border border-slate-200 p-8">
        <div class="flex flex-col lg:flex-row gap-4 mb-10">
          <!-- 검색바 -->
          <div class="relative flex-1 group">
            <Search class="absolute left-6 top-1/2 -translate-y-1/2 w-6 h-6 text-slate-400 group-focus-within:text-blue-500 transition-colors" />
            <input
              placeholder="제목, 내용 또는 #태그로 검색해보세요"
              v-model="searchQuery"
              @keyup.enter="handleSearch"
              class="w-full pl-16 pr-32 h-16 text-xl bg-slate-50 border border-transparent rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 transition-all placeholder:text-slate-400 font-bold text-slate-900 shadow-inner"
            />
            <button 
              @click="handleSearch"
              class="absolute right-3 top-1/2 -translate-y-1/2 bg-slate-900 text-white px-8 py-3 rounded-xl font-bold text-sm hover:bg-slate-800 transition-all shadow-lg active:scale-95"
            >
              검색
            </button>
          </div>
          
          <!-- 커스텀 정렬 드롭다운 -->
          <div class="relative min-w-[180px]" ref="sortRef">
            <button 
              @click="isSortOpen = !isSortOpen"
              class="w-full h-16 px-6 bg-white border border-slate-200 rounded-2xl flex items-center justify-between hover:border-slate-300 hover:bg-slate-50 transition-all focus:ring-4 focus:ring-blue-500/10"
            >
              <span class="text-base font-bold text-slate-700">{{ currentSortLabel }}</span>
              <ChevronDown class="w-5 h-5 text-slate-400 transition-transform duration-300" :class="{'rotate-180': isSortOpen}" />
            </button>

            <transition
              enter-active-class="transition duration-200 ease-out"
              enter-from-class="transform scale-95 opacity-0"
              enter-to-class="transform scale-100 opacity-100"
              leave-active-class="transition duration-150 ease-in"
              leave-from-class="transform scale-100 opacity-100"
              leave-to-class="transform scale-95 opacity-0"
            >
              <div v-if="isSortOpen" class="absolute right-0 mt-1 w-full bg-white rounded-2xl shadow-2xl border border-slate-100 py-2 z-50 ring-1 ring-black/5">
                <button
                  v-for="opt in sortOptions"
                  :key="opt.value"
                  @click="selectSort(opt.value)"
                  class="w-full px-5 py-3.5 text-left text-sm font-bold flex items-center justify-between transition-colors"
                  :class="sortBy === opt.value ? 'text-blue-600 bg-blue-50' : 'text-slate-600 hover:bg-slate-50'"
                >
                  {{ opt.label }}
                  <Check v-if="sortBy === opt.value" class="w-4 h-4" />
                </button>
              </div>
            </transition>
          </div>
        </div>

        <div class="pt-6 border-t border-slate-100 flex flex-col md:flex-row md:items-center gap-6">
          <div class="flex items-center gap-2 shrink-0">
            <TrendingUp class="w-5 h-5 text-rose-500" />
            <span class="text-sm font-black text-slate-800 uppercase tracking-widest">인기 태그</span>
          </div>
          
          <div v-if="isLoadingTags" class="flex flex-wrap gap-3">
            <div v-for="i in 8" :key="i" class="h-10 w-24 bg-slate-50 rounded-full animate-pulse border border-slate-100"></div>
          </div>
          
          <div v-else class="flex flex-wrap gap-2.5">
            <button
              v-for="tag in popularTags"
              :key="tag"
              @click="toggleTag(tag)"
              class="px-6 py-2.5 rounded-full text-sm font-bold transition-all duration-200"
              :class="
                searchQuery === tag
                  ? 'bg-blue-600 text-white shadow-md'
                  : 'bg-slate-50 text-slate-500 hover:bg-blue-50 hover:text-blue-600 border border-transparent hover:border-blue-100'
              "
            >
              #{{ tag }}
            </button>
            <div v-if="popularTags.length === 0" class="text-sm text-slate-400 font-medium py-2 px-2">
              등록된 태그가 없습니다.
            </div>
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
        v-for="plan in plans"
        :key="plan.id"
        class="group bg-white rounded-2xl shadow-sm hover:shadow-2xl transition-all duration-300 overflow-hidden border border-slate-100 flex flex-col cursor-pointer hover:-translate-y-1"
        style="backface-visibility: hidden; transform: translateZ(0);"
        @click="handleViewDetail(plan.id)"
      >
        <div class="relative h-48 overflow-hidden bg-slate-100 border-b border-slate-100">
          <img
            :src="plan.thumbnailUrl || '/images/default-thumbnail.jpg'"
            :alt="plan.title"
            class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
            @error="(e) => (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=1000&auto=format&fit=crop'"
          />
          <div class="absolute top-3 left-3 flex flex-col gap-2">
             <span v-if="userStore.isLoggedIn && plan.author === userStore.currentUser?.username" class="bg-blue-600 text-white text-[10px] font-black px-2.5 py-1 rounded-full uppercase tracking-wider shadow-md">
                My Plan
             </span>
          </div>
          <div class="absolute inset-0 bg-black/20 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center">
             <button @click.stop="handleForkPlan($event, plan.id)" class="bg-white text-slate-900 px-6 py-2.5 rounded-full font-bold shadow-xl flex items-center gap-2 hover:bg-blue-50 transform translate-y-2 group-hover:translate-y-0 transition-all">
                <GitFork class="w-4 h-4" /> 가져오기
            </button>
          </div>
        </div>

        <div class="p-7 flex flex-col flex-1">
          <h3 class="text-2xl font-black text-slate-900 mb-4 line-clamp-2 group-hover:text-blue-600 transition-colors tracking-tighter leading-tight">{{ plan.title }}</h3>
          <div class="text-sm text-slate-500 mb-5 flex items-center gap-2 font-medium">
            <div class="w-6 h-6 rounded-full bg-slate-200 overflow-hidden border border-slate-100">
               <img :src="plan.authorAvatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${plan.author}`" class="w-full h-full object-cover" />
            </div>
            by <span class="text-slate-700 font-bold">{{ plan.authorNickname }}</span>
          </div>
          <p class="text-base text-slate-600 line-clamp-4 mb-8 leading-relaxed font-medium">{{ plan.description || '여행 설명이 없습니다.' }}</p>
          <div class="flex flex-wrap gap-2 mb-8">
            <span v-for="tag in plan.tags.slice(0, 4)" :key="tag" class="text-[11px] font-bold text-slate-500 bg-slate-50 px-3 py-1.5 rounded-lg border border-slate-100 shadow-sm">#{{ tag }}</span>
          </div>
          <div class="mt-auto">
            <div class="grid grid-cols-3 gap-2 py-5 border-t border-slate-100 mb-2">
              <div class="flex flex-col items-center justify-center text-center gap-1.5"><MapPin class="w-5 h-5 text-slate-400" /><span class="text-xs font-black text-slate-700 uppercase tracking-tighter">{{ plan.places }} Spots</span></div>
              <div class="flex flex-col items-center justify-center text-center gap-1.5 border-l border-r border-slate-100"><Calendar class="w-5 h-5 text-slate-400" /><span class="text-xs font-black text-slate-700 uppercase tracking-tighter">{{ plan.duration }}</span></div>
              <div class="flex flex-col items-center justify-center text-center gap-1.5"><span class="text-lg font-black text-slate-400 leading-none">₩</span><span class="text-xs font-black text-slate-700 uppercase tracking-tighter">{{ (plan.budget / 10000).toLocaleString() }}만</span></div>
            </div>
            <div class="flex items-center justify-between pt-4 border-t border-slate-50 text-sm font-bold text-slate-400">
               <div class="flex items-center gap-2 transition-colors" :class="plan.isLiked ? 'text-red-500' : 'text-slate-400'"><Heart class="w-5 h-5" :class="{'fill-current': plan.isLiked}" /><span>{{ plan.likes }}</span></div>
               <div class="flex items-center gap-4"><div class="flex items-center gap-1.5"><GitFork class="w-5 h-5" /><span>{{ plan.forks }}</span></div><div class="flex items-center gap-1.5"><Eye class="w-5 h-5" /><span>{{ plan.views }}</span></div></div>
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

    <!-- Scroll to Top Button (동일 적용) -->
    <transition
      enter-active-class="transition duration-300 ease-out"
      enter-from-class="translate-y-10 opacity-0"
      enter-to-class="translate-y-0 opacity-100"
      leave-active-class="transition duration-200 ease-in"
      leave-from-class="translate-y-0 opacity-100"
      leave-to-class="translate-y-10 opacity-0"
    >
      <button
        v-if="showScrollTop"
        @click="scrollToTop"
        class="fixed bottom-8 right-8 z-50 w-14 h-14 bg-white border border-slate-100 rounded-full shadow-2xl flex items-center justify-center text-slate-900 hover:bg-slate-900 hover:text-white hover:-translate-y-1 transition-all duration-300 group"
        title="맨 위로"
      >
        <ArrowUp class="w-6 h-6 group-hover:animate-bounce" />
      </button>
    </transition>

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
@keyframes fadeInUp { to { opacity: 1; transform: translateY(0); } }
</style>