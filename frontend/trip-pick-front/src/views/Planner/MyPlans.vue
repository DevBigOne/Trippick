<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, watch } from "vue";
import { useRouter } from "vue-router";
import {
  Plus,
  Trash2,
  MapPin,
  Calendar,
  FolderOpen,
  ArrowRight,
  Edit,
  Search,
  ChevronDown,
  Check,
  ArrowUp,
} from "lucide-vue-next";
import { listMyPlans, deleteTravelPlan } from "../../api/planner";
import ConfirmModal from "@/components/ConfirmModal.vue";
import Pagination from "@/components/common/Pagination.vue";
import { useNotificationStore } from "@/stores/notification";
import { useUserStore } from "@/stores/user";
import { useClickOutside } from "@/composables/useClickOutside";

const router = useRouter();
const notificationStore = useNotificationStore();
const userStore = useUserStore();

const plans = ref<any[]>([]);
const isLoading = ref(false);

// Search & Pagination State
const searchQuery = ref("");
const sortBy = ref("latest"); // 'latest' | 'alphabetical'
const currentPage = ref(0);
const pageSize = 16;
const totalPages = ref(0);
const totalElements = ref(0);

// Scroll to Top Logic
const showScrollTop = ref(false);
const checkScroll = () => {
  showScrollTop.value = window.scrollY > 500;
};
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

// 정렬 드롭다운 상태
const isSortOpen = ref(false);
const sortRef = ref<HTMLElement | null>(null);
useClickOutside(sortRef, () => {
  isSortOpen.value = false;
});

const sortOptions = [
  { label: "최신순", value: "latest" },
  { label: "가나다순", value: "alphabetical" },
];

const currentSortLabel = computed(() => {
  return sortOptions.find(opt => opt.value === sortBy.value)?.label || "최신순";
});

const selectSort = (val: string) => {
  sortBy.value = val;
  isSortOpen.value = false;
  handleSearch(); // 정렬 변경 시 1페이지부터 다시 검색
};

const getPlanType = (plan: any) => {
  if (plan.originalPlanId) return { label: 'Forked', color: 'bg-amber-100 text-amber-700 border-amber-200' };
  
  // 로그인 중인데 아직 내 ID가 확인되지 않았다면, 일단 내 계획으로 간주 (Shared 오표기 방지)
  if (userStore.isLoggedIn && !userStore.currentUser?.id) {
    return { label: 'My Plan', color: 'bg-blue-100 text-blue-700 border-blue-200' };
  }
  
  // 내 ID가 명확히 있고, 계획의 소유자 ID와 다르다면 그때 Shared로 표시
  if (userStore.currentUser?.id && plan.userId !== userStore.currentUser.id) {
    return { label: 'Shared', color: 'bg-indigo-100 text-indigo-700 border-indigo-200' };
  }
  
  return { label: 'My Plan', color: 'bg-blue-100 text-blue-700 border-blue-200' };
};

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

const fetchMyPlans = async () => {
  isLoading.value = true;
  try {
    const response = await listMyPlans({
      keyword: searchQuery.value,
      sort: sortBy.value,
      page: currentPage.value,
      size: pageSize
    });
    if (response && response.data) {
      const pageData = response.data;
      totalPages.value = pageData.totalPageCount;
      totalElements.value = pageData.totalElementCount;
      
      plans.value = pageData.content.map((plan: any) => ({
        ...plan,
        duration: calculateDuration(plan.startDate, plan.endDate),
      }));
    }
  } catch (error) {
    console.error("내 여행 계획 로드 실패:", error);
  } finally {
    isLoading.value = false;
  }
};

const handleSearch = () => {
  currentPage.value = 0;
  fetchMyPlans();
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchMyPlans();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const goToDetail = (planId: string | number) => {
  router.push(`/plans/${planId}`);
};

const goToEditor = (planId: string | number, event?: Event) => {
  if (event) event.stopPropagation();
  if (planId === "new") {
    router.push("/planner/create");
  } else {
    router.push(`/planner/${planId}`);
  }
};

const handleDeletePlan = (planId: string | number, event: Event) => {
  event.stopPropagation();
  openConfirm(
    "계획 삭제",
    "정말 이 여행 계획을 삭제하시겠습니까? 복구할 수 없습니다.",
    "danger",
    async () => {
      try {
        await deleteTravelPlan(String(planId));
        notificationStore.show(
          "삭제 완료",
          "여행 계획이 삭제되었습니다.",
          "success"
        );
        fetchMyPlans();
      } catch (error) {
        notificationStore.show("오류", "삭제 중 문제가 발생했습니다.", "error");
      }
    }
  );
};

onMounted(() => {
  fetchMyPlans();
  window.addEventListener("scroll", checkScroll);
});

// 내 정보가 뒤늦게 로드될 경우를 대비해 ID를 감시하여 타입 라벨을 최신화
watch(() => userStore.currentUser?.id, (newId) => {
  if (newId) {
    // 이미 불러온 데이터가 있다면, 껍데기만 살짝 건드려 렌더링 유도
    plans.value = [...plans.value];
  }
});

onUnmounted(() => {
  window.removeEventListener("scroll", checkScroll);
});
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
    <!-- Header -->
    <div
      class="flex flex-col md:flex-row justify-between items-center mb-12 gap-6"
    >
      <div class="no-select text-center md:text-left">
        <span
          class="inline-block py-1 px-3 rounded-full bg-slate-100 text-slate-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4"
        >
          My Journey
        </span>
        <h1
          class="text-4xl md:text-5xl font-black text-slate-900 mb-2 tracking-tighter no-select"
        >
          나의 여행 보관함
        </h1>
        <p class="text-lg text-slate-600 font-medium no-select">
          당신만의 특별한 여행 계획들을 한눈에 확인하고 관리하세요
        </p>
      </div>
      <button
        @click="goToEditor('new')"
        class="flex items-center gap-2 bg-slate-900 hover:bg-slate-800 text-white px-8 py-4 rounded-2xl font-bold text-lg shadow-xl shadow-slate-200 transition-all duration-300 hover:-translate-y-1 shrink-0"
      >
        <Plus class="w-5 h-5" />
        새로운 여행 만들기
      </button>
    </div>

    <!-- 검색 및 정렬 영역 -->
    <div class="mb-12">
      <div class="bg-white rounded-[2rem] shadow-sm border border-slate-100 p-6">
        <div class="flex flex-col lg:flex-row gap-4">
          <div class="relative group flex-1">
            <Search class="absolute left-6 top-1/2 -translate-y-1/2 w-6 h-6 text-slate-400 group-focus-within:text-blue-500 transition-colors" />
            <input
              placeholder="내가 만든 여행 계획 제목이나 설명을 검색해보세요"
              v-model="searchQuery"
              @keyup.enter="handleSearch"
              class="w-full pl-16 pr-32 h-16 text-lg bg-slate-50 border-transparent rounded-2xl focus:outline-none focus:bg-white focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 transition-all font-bold text-slate-900 shadow-inner"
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
              class="w-full h-16 px-6 bg-white border border-slate-200 rounded-2xl flex items-center justify-between hover:border-slate-300 hover:bg-slate-50 transition-all focus:ring-4 focus:ring-blue-500/10 shadow-sm"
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
      </div>
    </div>

    <!-- 로딩 상태 -->
    <div
      v-if="isLoading"
      class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-8"
    >
      <div
        v-for="i in 4"
        :key="i"
        class="bg-white h-[450px] rounded-2xl shadow-sm border border-slate-100 animate-pulse"
      ></div>
    </div>

    <!-- 계획 없음 -->
    <div
      v-else-if="plans.length === 0"
      class="text-center py-32 bg-white rounded-3xl border-2 border-dashed border-slate-200"
    >
      <div
        class="bg-slate-50 w-24 h-24 rounded-full flex items-center justify-center mx-auto mb-6"
      >
        <FolderOpen class="w-10 h-10 text-slate-300" />
      </div>
      <h3 class="text-2xl font-black text-slate-900 mb-3 tracking-tight">
        아직 여행 계획이 없습니다
      </h3>
      <p class="text-slate-500 font-medium mb-8">
        첫 번째 여행을 계획해보세요!
      </p>
      <button
        @click="goToEditor('new')"
        class="text-blue-600 font-bold hover:text-blue-700 flex items-center gap-2 mx-auto transition-colors"
      >
        지금 시작하기 <ArrowRight class="w-4 h-4" />
      </button>
    </div>

    <!-- 계획 리스트 -->
    <div
      v-else
      class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-8"
    >
      <div
        v-for="plan in plans"
        :key="plan.id"
        class="group bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 overflow-hidden border border-slate-200 hover:border-blue-200 flex flex-col cursor-pointer transform-gpu hover:-translate-y-1"
        @click="goToDetail(plan.id)"
      >
        <!-- 썸네일 -->
        <div
          class="relative h-56 overflow-hidden bg-slate-100 border-b border-slate-50"
        >
          <img
            :src="plan.thumbnailUrl || '/images/default-thumbnail.jpg'"
            :alt="plan.title"
            class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
            @error="(e) => (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=1000&auto=format&fit=crop'"
          />

          <!-- 성격 구분 배지 -->
          <div class="absolute top-3 left-3 flex flex-col gap-2">
            <span 
              class="px-2.5 py-1 rounded-full text-[10px] font-black uppercase tracking-wider border shadow-sm"
              :class="getPlanType(plan).color"
            >
              {{ getPlanType(plan).label }}
            </span>
          </div>

          <!-- 액션 버튼 -->
          <div class="absolute top-3 right-3 flex gap-2 opacity-0 group-hover:opacity-100 transition-all duration-300">
            <!-- 편집 버튼 -->
            <button
              @click="goToEditor(plan.id, $event)"
              class="p-2 bg-white/90 backdrop-blur-md hover:bg-slate-900 hover:text-white text-slate-400 rounded-full transition-all shadow-sm"
              title="편집"
            >
              <Edit class="w-4 h-4" />
            </button>
            
            <!-- 삭제 버튼 -->
            <button
              @click="handleDeletePlan(plan.id, $event)"
              class="p-2 bg-white/90 backdrop-blur-md hover:bg-red-500 hover:text-white text-slate-400 rounded-full transition-all shadow-sm"
              title="삭제"
            >
              <Trash2 class="w-4 h-4" />
            </button>
          </div>
        </div>

        <!-- 컨텐츠 -->
        <div class="p-6 flex flex-col flex-1">
          <h3
            class="text-xl font-black text-slate-900 mb-3 line-clamp-1 group-hover:text-blue-600 transition-colors tracking-tight"
          >
            {{ plan.title }}
          </h3>

          <p
            class="text-base text-slate-600 line-clamp-2 mb-6 leading-relaxed font-medium"
          >
            {{ plan.description || "여행 설명이 없습니다." }}
          </p>

          <!-- 상세 정보 (하단 고정) -->
          <div class="mt-auto">
            <div
              class="grid grid-cols-3 gap-2 py-4 border-t border-slate-100 mb-2"
            >
              <div
                class="flex flex-col items-center justify-center text-center gap-1"
              >
                <MapPin class="w-4 h-4 text-slate-400" />
                <span class="text-xs font-black text-slate-700"
                  >{{ plan.placeCount || 0 }}곳</span
                >
              </div>
              <div
                class="flex flex-col items-center justify-center text-center gap-1 border-l border-r border-slate-100"
              >
                <Calendar class="w-4 h-4 text-slate-400" />
                <span class="text-xs font-black text-slate-700">{{
                  plan.duration
                }}</span>
              </div>
              <div
                class="flex flex-col items-center justify-center text-center gap-1"
              >
                <span class="text-sm font-black text-slate-400">₩</span>
                <span class="text-xs font-black text-slate-700"
                  >{{
                    plan.totalCost
                      ? (plan.totalCost / 10000).toLocaleString()
                      : 0
                  }}만</span
                >
              </div>
            </div>

            <div
              class="pt-3 border-t border-slate-50 flex items-center justify-between text-[10px] font-bold text-slate-400"
            >
              <span
                >{{
                  plan.startDate
                    ? new Date(plan.startDate).toLocaleDateString()
                    : "날짜 미정"
                }}
                출발</span
              >
              <span class="text-slate-300">#{{ plan.id }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 페이지네이션 -->
    <div class="mt-16">
      <Pagination
        :current-page="currentPage"
        :total-pages="totalPages"
        @page-change="handlePageChange"
      />
    </div>

    <!-- Scroll to Top Button -->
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
