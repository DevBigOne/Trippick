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
  Siren,
  Calendar,
  Coins,
} from "lucide-vue-next";
import CommonMap from "../components/map/CommonMap.vue";
import CommentSection from "../components/planner/CommentSection.vue";
import ReportModal from "../components/ReportModal.vue";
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
    nickname: string;
    avatar?: string;
  };
  thumbnailUrl?: string;
  days: {
    dayNumber: number;
    date: string;
    places: Place[];
  }[];
  tags: string[];
  viewCount: number;
  likeCount: number;
  forkCount: number;
  isLiked?: boolean;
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
const isReportModalOpen = ref(false);
const likeCount = ref(0);
const activeTab = ref("places");
const plan = ref<CommunityTravelPlan | null>(null);

const fetchDetail = async () => {
  try {
    const { data } = await getTravelPlanDetail(planId);
    const mappedData = {
      ...data,
      stats: {
        views: data.viewCount || 0,
        forks: data.forkCount || 0,
        likes: data.likeCount || 0,
        comments: 0,
      },
      author: {
        name: data.authorName || "익명",
        nickname: data.authorNickname || data.authorName || "익명",
        avatar: data.authorProfileImage || "",
      },
    };
    plan.value = mappedData;
    if (data.isLiked !== undefined) {
      isLiked.value = data.isLiked;
      likeCount.value = data.likeCount || 0;
    }
  } catch (error) {
    console.error("상세 조회 실패:", error);
    notificationStore.show("오류", "존재하지 않거나 삭제된 여행 계획입니다.", "error");
    router.push("/community");
  }
};

onMounted(() => {
  fetchDetail();
  increaseViewCount(planId).catch((err) => console.error("조회수 증가 실패", err));
});

const allPlaces = computed(() => {
  if (!plan.value) return [];
  return plan.value.days.flatMap((day, index) =>
    day.places.map((place) => ({ ...place, dayIndex: index }))
  );
});

const totalBudget = computed(() =>
  allPlaces.value.reduce((sum, place) => sum + (place.cost || 0), 0)
);

const handleLike = async () => {
  if (!plan.value) return;
  const previousIsLiked = isLiked.value;
  isLiked.value = !isLiked.value;
  likeCount.value = isLiked.value ? likeCount.value + 1 : likeCount.value - 1;
  try { await toggleLike(planId); } 
  catch (error) {
    isLiked.value = previousIsLiked;
    likeCount.value = previousIsLiked ? likeCount.value + 1 : likeCount.value - 1;
    notificationStore.show("알림", "로그인이 필요합니다.", "info");
  }
};

const formatDate = (dateValue: any, fallbackDate: any = null) => {
  const targetDate = dateValue || fallbackDate;
  if (!targetDate) return "-";
  if (Array.isArray(targetDate)) {
    const [year, month, day] = targetDate;
    return `${year}. ${month}. ${day}.`;
  }
  const d = new Date(targetDate);
  if (isNaN(d.getTime())) return "-";
  return d.toLocaleDateString("ko-KR");
};

const handleFork = async () => {
  if (!plan.value) return;
  openConfirm("계획 가져오기", "이 여행 계획을 내 보관함으로 복사하시겠습니까?", "info", async () => {
    try {
      const { data } = await forkTravelPlan(plan.value?.id || "");
      notificationStore.show("성공", "여행 계획을 성공적으로 가져왔습니다.", "success");
      setTimeout(() => {
        openConfirm("페이지 이동", "편집 페이지로 이동하시겠습니까?", "info", () => {
          router.push(`/planner/${data.newPlanId}`);
        });
      }, 500);
    } catch (error) { notificationStore.show("알림", "로그인이 필요합니다.", "info"); }
  });
};

const handleBack = () => { router.push("/community"); };

const goToCommunityWithTag = (tag: string) => {
  router.push({
    path: "/community",
    query: { tag: tag }
  });
};

const getPlaceType = (id: number) => {
  const types: Record<number, string> = { 12: "attraction", 14: "culture", 15: "festival", 25: "course", 28: "sports", 32: "accommodation", 38: "shopping", 39: "restaurant" };
  return types[id] || "other";
};

const getPlaceTypeInfo = (type: string) => {
  const infos: Record<string, any> = {
    attraction: { label: "관광지", color: "bg-blue-100 text-blue-700" },
    culture: { label: "문화시설", color: "bg-indigo-100 text-indigo-700" },
    festival: { label: "축제", color: "bg-pink-100 text-pink-700" },
    sports: { label: "레포츠", color: "bg-green-100 text-green-700" },
    accommodation: { label: "숙박", color: "bg-purple-100 text-purple-700" },
    shopping: { label: "쇼핑", color: "bg-yellow-100 text-yellow-700" },
    restaurant: { label: "음식점", color: "bg-orange-100 text-orange-700" },
    other: { label: "기타", color: "bg-gray-100 text-gray-700" }
  };
  return infos[type] || infos.other;
};

const categoryBudgets = computed(() => {
  const categories = ["attraction", "culture", "festival", "sports", "accommodation", "shopping", "restaurant"];
  return categories.map((type) => {
    const categoryPlaces = allPlaces.value.filter((p) => getPlaceType(p.contentTypeId) === type);
    if (categoryPlaces.length === 0) return null;
    const categoryTotal = categoryPlaces.reduce((sum, p) => sum + (p.cost || 0), 0);
    return { type, total: categoryTotal, percentage: ((categoryTotal / totalBudget.value) * 100).toFixed(1), count: categoryPlaces.length, ...getPlaceTypeInfo(type) };
  }).filter((item) => item !== null);
});
</script>

<template>
  <div v-if="plan" class="min-h-screen bg-slate-50 pb-24">
    <div class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 뒤로가기 -->
      <button @click="handleBack" class="mb-8 flex items-center gap-2 text-sm font-black text-slate-400 hover:text-slate-900 transition-colors uppercase tracking-widest px-2">
        <ArrowLeft class="w-4 h-4" /> Back to Community
      </button>

      <!-- 헤더 섹션 -->
      <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden mb-10">
        <!-- 썸네일 -->
        <div class="relative w-full h-[400px] bg-slate-100">
          <img v-if="plan.thumbnailUrl" :src="plan.thumbnailUrl" class="w-full h-full object-cover" />
          <div v-else class="w-full h-full flex items-center justify-center text-slate-300 font-black text-6xl uppercase tracking-tighter">TripPick</div>
          <div class="absolute inset-0 bg-gradient-to-t from-black/60 via-transparent to-transparent"></div>
          <div class="absolute bottom-10 left-10 text-white">
            <h1 class="text-5xl font-black tracking-tighter mb-4">{{ plan.title }}</h1>
            <div class="flex items-center gap-4 text-sm font-bold text-white/80">
              <div class="flex items-center gap-2"><div class="w-8 h-8 rounded-full bg-white/20 backdrop-blur-sm overflow-hidden border border-white/30"><img :src="plan.author.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${plan.author.name}`" class="w-full h-full object-cover" /></div>{{ plan.author.nickname }}</div>
              <span>•</span><span>{{ formatDate(plan.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="p-10">
          <div class="flex flex-col lg:flex-row gap-12 mb-10">
            <!-- Left: Description -->
            <div class="flex-1">
              <h3 class="text-2xl font-black text-slate-900 mb-6">여행 소개</h3>
              <p class="text-lg text-slate-600 font-medium leading-relaxed break-keep whitespace-pre-wrap">{{ plan.description || '이 여행에 대한 설명이 없습니다.' }}</p>
            </div>

            <!-- Right: Travel Summary Card -->
            <div class="w-full lg:w-[340px] shrink-0">
              <div class="bg-slate-50 rounded-3xl p-6 border border-slate-100">
                <h4 class="text-sm font-black text-slate-400 uppercase tracking-widest mb-5">Travel Summary</h4>
                <div class="space-y-4">
                  <!-- 기간 -->
                  <div class="bg-white p-4 rounded-2xl border border-slate-100 flex items-center justify-between shadow-sm">
                    <div class="flex items-center gap-3">
                      <div class="p-2 bg-blue-50 text-blue-600 rounded-lg"><Calendar class="w-4 h-4" /></div>
                      <span class="text-sm font-bold text-slate-600">총 기간</span>
                    </div>
                    <span class="text-base font-black text-slate-900">{{ plan.days.length }}일</span>
                  </div>
                  <!-- 장소 -->
                  <div class="bg-white p-4 rounded-2xl border border-slate-100 flex items-center justify-between shadow-sm">
                    <div class="flex items-center gap-3">
                      <div class="p-2 bg-purple-50 text-purple-600 rounded-lg"><MapPin class="w-4 h-4" /></div>
                      <span class="text-sm font-bold text-slate-600">방문 장소</span>
                    </div>
                    <span class="text-base font-black text-slate-900">{{ allPlaces.length }}곳</span>
                  </div>
                  <!-- 예산 -->
                  <div class="bg-white p-4 rounded-2xl border border-slate-100 flex items-center justify-between shadow-sm">
                    <div class="flex items-center gap-3">
                      <div class="p-2 bg-green-50 text-green-600 rounded-lg"><Coins class="w-4 h-4" /></div>
                      <span class="text-sm font-bold text-slate-600">예상 경비</span>
                    </div>
                    <span class="text-base font-black text-slate-900">₩{{ totalBudget.toLocaleString() }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="plan.tags && plan.tags.length > 0" class="flex flex-wrap gap-2 mt-10">
            <button 
              v-for="tag in plan.tags" 
              :key="tag" 
              @click="goToCommunityWithTag(tag)"
              class="bg-slate-50 text-slate-500 text-xs font-black px-4 py-2 rounded-xl border border-slate-100 shadow-sm hover:bg-blue-50 hover:text-blue-600 hover:border-blue-100 transition-all active:scale-95"
            >
              #{{ tag }}
            </button>
          </div>

          <div class="flex flex-wrap items-center justify-between gap-6 pt-6 border-t border-slate-50">
            <div class="flex items-center gap-8 text-sm font-black text-slate-400 uppercase tracking-widest">
              <div class="flex items-center gap-2"><Eye class="w-5 h-5" /> {{ plan.stats.views.toLocaleString() }}</div>
              <div class="flex items-center gap-2"><GitFork class="w-5 h-5" /> {{ plan.stats.forks }}</div>
              <div class="flex items-center gap-2" :class="{'text-red-500': isLiked}"><Heart class="w-5 h-5" :class="{'fill-current': isLiked}" /> {{ likeCount }}</div>
            </div>
            <div class="flex gap-3">
              <button @click="scrollToComments" class="p-4 rounded-2xl bg-white border border-slate-100 text-slate-400 hover:text-blue-600 hover:bg-blue-50 transition-all shadow-sm" title="댓글 보기"><MessageCircle class="w-6 h-6" /></button>
              <button @click="handleLike" class="p-4 rounded-2xl border transition-all" :class="isLiked ? 'bg-red-50 border-red-100 text-red-500' : 'bg-white border-slate-100 text-slate-400 hover:bg-slate-50'"><Heart class="w-6 h-6" :class="{'fill-current': isLiked}" /></button>
              <button @click="isReportModalOpen = true" class="p-4 rounded-2xl bg-white border border-slate-100 text-slate-300 hover:text-red-500 hover:bg-red-50 transition-all shadow-sm" title="부적절한 게시글 신고"><Siren class="w-6 h-6" /></button>
            </div>
          </div>
        </div>
      </div>

      <!-- 본문 컨텐츠 (탭) -->
      <div class="space-y-10">
        <div class="flex bg-white p-1.5 rounded-2xl shadow-sm border border-slate-100 ring-1 ring-black/5">
          <button v-for="tab in [{id:'places', label:'일정 목록'}, {id:'map', label:'전체 지도'}, {id:'budget', label:'예산'}]" :key="tab.id" @click="activeTab = tab.id" :class="['flex-1 py-3 rounded-xl text-sm font-black transition-all', activeTab === tab.id ? 'bg-slate-900 text-white shadow-lg' : 'text-slate-500 hover:bg-slate-50']">{{ tab.label }}</button>
        </div>

        <!-- 일정 목록 -->
        <div v-if="activeTab === 'places'" class="space-y-8 animate-in fade-in slide-in-from-bottom-4 duration-500">
          <div v-for="day in plan.days" :key="day.dayNumber" class="bg-white rounded-[2rem] shadow-sm border border-slate-100 overflow-hidden">
            <div class="px-8 py-6 bg-slate-50/50 border-b border-slate-100 flex items-center justify-between">
              <div><h3 class="text-xl font-black text-slate-900">Day {{ day.dayNumber }}</h3><p class="text-xs font-bold text-slate-400 uppercase tracking-widest mt-1">{{ formatDate(day.date) }}</p></div>
              <span class="px-3 py-1 bg-white text-blue-600 rounded-lg text-[10px] font-black border border-blue-50 shadow-sm">{{ day.places.length }} SPOTS</span>
            </div>
            <div class="divide-y divide-slate-50">
              <div v-for="(place, idx) in day.places" :key="place.id" class="p-8 hover:bg-slate-50/30 transition-colors flex gap-6">
                <div class="w-10 h-10 rounded-xl bg-slate-900 text-white flex items-center justify-center font-black text-sm shadow-lg shrink-0">{{ idx + 1 }}</div>
                <div class="flex-1 min-w-0">
                  <div class="flex items-start justify-between mb-2">
                    <div><div class="flex items-center gap-2 mb-1"><h4 class="text-lg font-black text-slate-900 truncate">{{ place.name }}</h4><span class="px-2 py-0.5 rounded-md text-[9px] font-black uppercase border" :class="getPlaceTypeInfo(getPlaceType(place.contentTypeId)).color">{{ getPlaceTypeInfo(getPlaceType(place.contentTypeId)).label }}</span></div><p class="text-sm font-bold text-slate-400 truncate">{{ place.address }}</p></div>
                    <div class="text-xl font-black text-slate-900">₩{{ (place.cost || 0).toLocaleString() }}</div>
                  </div>
                  <div v-if="place.memo" class="bg-slate-50 p-4 rounded-xl text-sm font-medium text-slate-600 border border-slate-100 mt-4">{{ place.memo }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 지도 탭 -->
        <div v-if="activeTab === 'map'" class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden h-[700px] animate-in zoom-in-95 duration-500"><CommonMap :places="allPlaces" :attractions="[]" /></div>

        <!-- 예산 탭 -->
        <div v-if="activeTab === 'budget'" class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 p-10 animate-in fade-in duration-500">
          <h2 class="text-3xl font-black text-slate-900 mb-2 tracking-tighter">예산</h2>
          <p class="text-slate-400 font-bold mb-8 uppercase tracking-[0.2em] text-[10px]">예상 경비</p>
          <div class="text-6xl font-black text-blue-600 mb-12 tracking-tighter">₩{{ totalBudget.toLocaleString() }}</div>
          <div class="space-y-8">
            <div v-for="cat in categoryBudgets" :key="cat.type" class="space-y-3">
              <div class="flex justify-between items-end"><div class="flex items-center gap-2"><span class="text-lg font-black text-slate-800">{{ cat.label }}</span><span class="text-xs font-bold text-slate-400">{{ cat.count }}건</span></div><div class="text-right"><div class="text-lg font-black text-slate-900">₩{{ cat.total.toLocaleString() }}</div><div class="text-[10px] font-black text-blue-500 uppercase">{{ cat.percentage }}%</div></div></div>
              <div class="w-full h-3 bg-slate-50 rounded-full overflow-hidden border border-slate-100 shadow-inner"><div class="h-full bg-blue-600 rounded-full transition-all duration-1000" :style="{ width: `${cat.percentage}%` }"></div></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 댓글 섹션 -->
      <div ref="commentSectionRef" class="mt-20 border-t border-slate-100 pt-20 animate-in fade-in duration-700">
        <CommentSection :planId="planId" />
      </div>
    </div>

    <!-- 공용 컴포넌트들 -->
    <ReportModal :isOpen="isReportModalOpen" targetType="PLAN" :targetId="planId" @close="isReportModalOpen = false" />
    <ConfirmModal :isOpen="confirmState.isOpen" :title="confirmState.title" :message="confirmState.message" :type="confirmState.type" @close="confirmState.isOpen = false" @confirm="handleConfirmAction" />

    <!-- 플로팅 Fork 버튼 -->
    <div class="fixed bottom-10 right-10 z-[60] animate-in fade-in slide-in-from-bottom-10 duration-500">
      <button 
        @click="handleFork" 
        class="flex items-center gap-3 px-8 py-5 bg-slate-900 text-white rounded-[2rem] font-black text-lg shadow-[0_20px_50px_rgba(0,0,0,0.3)] hover:bg-slate-800 hover:-translate-y-1 active:scale-95 transition-all duration-300 group"
      >
        <div class="bg-white/20 p-2 rounded-xl group-hover:rotate-12 transition-transform">
          <GitFork class="w-6 h-6" />
        </div>
        <span class="tracking-tighter">계획 가져오기</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
.fade-in { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>