<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import {
  Bell, Pin, Calendar, ChevronRight, Search, TrendingUp,
  AlertCircle, Sparkles, Megaphone, ChevronLeft, ChevronsLeft,
  ChevronsRight, Info
} from "lucide-vue-next";
import axios from "axios";
import { useUserStore } from "@/stores/user";
import { storeToRefs } from "pinia";

const userStore = useUserStore();
const { isAdmin } = storeToRefs(userStore);

// State
const notices = ref<any[]>([]);
const pinnedNotices = ref<any[]>([]);
const selectedNotice = ref<any>(null);
const isLoading = ref(false);

// Filter & Pagination
const searchQuery = ref("");
const currentPage = ref(1);
const totalPages = ref(1);
const limit = 8;

const categories = ["전체", "안내", "점검", "이벤트", "긴급"];
const selectedCategory = ref("전체");

const loadNotices = async () => {
  isLoading.value = true;
  try {
    // 1. 고정 공지 가져오기 (첫 페이지일 때만 또는 항상)
    if (currentPage.value === 1) {
      const pinnedRes = await axios.get("/api/notices/pinned");
      pinnedNotices.value = pinnedRes.data;
    }

    // 2. 일반 공지 가져오기
    const res = await axios.get("/api/notices", {
      params: {
        keyword: searchQuery.value,
        page: currentPage.value,
        limit: limit
      }
    });
    
    // 고정 공지가 목록에 중복될 수 있으므로 필터링 (선택 사항)
    notices.value = res.data.notices.filter((n: any) => !n.isPinned);
    totalPages.value = res.data.totalPages;
  } catch (error) {
    console.error("Failed to load notices:", error);
  } finally {
    isLoading.value = false;
  }
};

const fetchDetail = async (id: number) => {
  try {
    const res = await axios.get(`/api/notices/${id}`);
    selectedNotice.value = res.data;
    // 상세 조회 시 목록의 조회수도 업데이트 (선택 사항)
    const notice = notices.value.find(n => n.id === id) || pinnedNotices.value.find(n => n.id === id);
    if (notice) notice.viewCount++;
  } catch (error) {
    console.error("Failed to fetch notice detail:", error);
  }
};

const handleSearch = () => {
  currentPage.value = 1;
  loadNotices();
};

const changePage = (page: number) => {
  if (page < 1 || page > totalPages.value) return;
  currentPage.value = page;
  loadNotices();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return "-";
  const date = new Date(dateStr);
  return `${date.getFullYear()}.${String(date.getMonth() + 1).padStart(2, '0')}.${String(date.getDate()).padStart(2, '0')}`;
};

const getCategoryStyles = (category: string) => {
  switch (category) {
    case "긴급": return "bg-red-50 text-red-600 border-red-100";
    case "이벤트": return "bg-purple-50 text-purple-600 border-purple-100";
    case "점검": return "bg-amber-50 text-amber-600 border-amber-100";
    default: return "bg-blue-50 text-blue-600 border-blue-100";
  }
};

const getCategoryIcon = (category: string) => {
  switch (category) {
    case "긴급": return AlertCircle;
    case "이벤트": return Megaphone;
    case "점검": return Sparkles;
    default: return Info;
  }
};

onMounted(() => {
  loadNotices();
});

// 검색어 입력 시 실시간 필터링 (디바운싱 없이 우선 구현)
watch(selectedCategory, () => {
  // 실제 백엔드에 카테고리 필터가 있다면 API 호출, 없다면 클라이언트 필터
  // 현재는 keyword 검색에 포함시키거나 전체 로드
  handleSearch();
});
</script>

<template>
  <div class="min-h-screen bg-gray-50/50 pb-20">
    <!-- Hero Section -->
    <div class="bg-white border-b border-gray-200 pt-12 pb-8 mb-8">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex flex-col md:flex-row md:items-end justify-between gap-6">
          <div>
            <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-blue-50 text-blue-600 text-xs font-bold mb-4 uppercase tracking-wider">
              <Bell class="w-3 h-3" /> Notice & News
            </div>
            <h1 class="text-4xl font-extrabold text-gray-900 tracking-tight mb-2">공지사항</h1>
            <p class="text-lg text-gray-500">TripPick의 새로운 소식과 안내사항을 전해드립니다.</p>
          </div>
          
          <!-- 관리자용 대시보드 이동 버튼 (선택 사항) -->
          <router-link v-if="isAdmin" to="/admin" class="inline-flex items-center gap-2 px-5 py-2.5 bg-gray-900 text-white rounded-xl font-bold hover:bg-gray-800 transition-all shadow-lg shadow-gray-200">
            관리자 모드 이동
          </router-link>
        </div>

        <!-- Search Bar -->
        <div class="mt-10 relative max-w-2xl">
          <Search class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
          <input 
            v-model="searchQuery"
            @keyup.enter="handleSearch"
            type="text" 
            placeholder="궁금한 내용을 검색해보세요" 
            class="w-full pl-12 pr-24 py-4 bg-gray-50 border border-gray-200 rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:border-blue-500 outline-none transition-all text-gray-900"
          />
          <button 
            @click="handleSearch"
            class="absolute right-2 top-1/2 -translate-y-1/2 px-5 py-2 bg-blue-600 text-white font-bold rounded-xl hover:bg-blue-700 transition-all"
          >
            검색
          </button>
        </div>
      </div>
    </div>

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="grid grid-cols-1 lg:grid-cols-12 gap-8">
        
        <!-- Notice List (L) -->
        <div class="lg:col-span-5 space-y-4">
          <!-- Pinned Section -->
          <div v-if="currentPage === 1 && pinnedNotices.length > 0" class="space-y-3 mb-8">
            <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest flex items-center gap-2 px-1">
              <Pin class="w-3 h-3 text-blue-500" /> 중요 공지사항
            </h3>
            <div 
              v-for="notice in pinnedNotices" 
              :key="'pinned-'+notice.id"
              @click="fetchDetail(notice.id)"
              class="group relative bg-blue-50/50 border border-blue-100 rounded-2xl p-5 cursor-pointer transition-all hover:shadow-md hover:border-blue-200"
              :class="{'ring-2 ring-blue-500 border-transparent': selectedNotice?.id === notice.id}"
            >
              <div class="flex items-start justify-between gap-4 mb-3">
                <span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-white border border-blue-100 text-blue-600 text-[10px] font-bold">
                  <component :is="getCategoryIcon(notice.category)" class="w-3 h-3" />
                  {{ notice.category }}
                </span>
                <span class="text-[10px] font-bold text-blue-400 bg-white px-2 py-1 rounded-md border border-blue-50">PINNED</span>
              </div>
              <h4 class="font-bold text-gray-900 leading-snug group-hover:text-blue-600 transition-colors mb-2">{{ notice.title }}</h4>
              <div class="flex items-center gap-4 text-[11px] text-gray-400 font-medium">
                <span class="flex items-center gap-1"><Calendar class="w-3 h-3" /> {{ formatDate(notice.createdAt) }}</span>
                <span class="flex items-center gap-1"><TrendingUp class="w-3 h-3" /> {{ notice.viewCount }} views</span>
              </div>
            </div>
          </div>

          <!-- Regular Section -->
          <div class="space-y-3">
            <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest px-1">일반 소식</h3>
            <div 
              v-for="notice in notices" 
              :key="notice.id"
              @click="fetchDetail(notice.id)"
              class="group bg-white border border-gray-100 rounded-2xl p-5 cursor-pointer transition-all hover:shadow-md hover:border-blue-200"
              :class="{'ring-2 ring-blue-500 border-transparent bg-blue-50/30': selectedNotice?.id === notice.id}"
            >
              <div class="flex items-center gap-2 mb-3">
                <span class="inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[10px] font-bold border" :class="getCategoryStyles(notice.category)">
                  {{ notice.category }}
                </span>
              </div>
              <h4 class="font-bold text-gray-900 leading-snug group-hover:text-blue-600 transition-colors mb-2 line-clamp-1">{{ notice.title }}</h4>
              <div class="flex items-center gap-4 text-[11px] text-gray-400 font-medium">
                <span>{{ formatDate(notice.createdAt) }}</span>
                <span class="w-1 h-1 rounded-full bg-gray-200"></span>
                <span>{{ notice.viewCount }} views</span>
              </div>
            </div>

            <div v-if="notices.length === 0 && !isLoading" class="py-20 text-center bg-white rounded-3xl border border-dashed border-gray-200">
              <Search class="w-10 h-10 text-gray-200 mx-auto mb-4" />
              <p class="text-gray-400 font-medium">검색 결과가 없습니다.</p>
            </div>
          </div>

          <!-- Pagination -->
          <div v-if="totalPages > 1" class="flex items-center justify-center gap-2 pt-6">
            <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="p-2 rounded-xl bg-white border border-gray-200 text-gray-400 disabled:opacity-30 hover:bg-gray-50 transition-all">
              <ChevronLeft class="w-5 h-5" />
            </button>
            <div class="flex gap-1">
              <button 
                v-for="p in totalPages" :key="p"
                @click="changePage(p)"
                class="w-10 h-10 rounded-xl text-sm font-bold transition-all"
                :class="p === currentPage ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'bg-white border border-gray-200 text-gray-500 hover:bg-gray-50'"
              >
                {{ p }}
              </button>
            </div>
            <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="p-2 rounded-xl bg-white border border-gray-200 text-gray-400 disabled:opacity-30 hover:bg-gray-50 transition-all">
              <ChevronRight class="w-5 h-5" />
            </button>
          </div>
        </div>

        <!-- Notice Detail (R) -->
        <div class="lg:col-span-7">
          <div v-if="selectedNotice" class="bg-white rounded-3xl border border-gray-100 shadow-xl shadow-gray-100 overflow-hidden sticky top-24">
            <div class="p-8 border-b border-gray-100">
              <div class="flex items-center gap-3 mb-6">
                <span class="px-3 py-1 rounded-full text-xs font-bold border" :class="getCategoryStyles(selectedNotice.category)">
                  {{ selectedNotice.category }}
                </span>
                <span class="text-xs text-gray-400 font-medium">{{ formatDate(selectedNotice.createdAt) }}</span>
                <span v-if="selectedNotice.isPinned" class="ml-auto inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-blue-50 text-blue-600 text-[10px] font-bold uppercase">
                  <Pin class="w-3 h-3" /> Pinned
                </span>
              </div>
              <h2 class="text-3xl font-extrabold text-gray-900 leading-tight mb-6">{{ selectedNotice.title }}</h2>
              <div class="flex items-center gap-4">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-full bg-gradient-to-tr from-blue-500 to-purple-500 flex items-center justify-center text-white font-bold text-sm shadow-md">
                    {{ selectedNotice.authorNickname?.charAt(0) || 'A' }}
                  </div>
                  <div>
                    <p class="text-sm font-bold text-gray-900">{{ selectedNotice.authorNickname || '관리자' }}</p>
                    <p class="text-[11px] text-gray-400 font-medium">TripPick Official Team</p>
                  </div>
                </div>
                <div class="ml-auto flex items-center gap-2 text-xs text-gray-400 bg-gray-50 px-3 py-1.5 rounded-full">
                  <TrendingUp class="w-3.5 h-3.5" />
                  조회수 <span class="font-bold text-gray-600">{{ selectedNotice.viewCount }}</span>
                </div>
              </div>
            </div>
            <div class="p-8 lg:p-10">
              <div class="prose prose-blue max-w-none">
                <p class="text-gray-700 leading-[1.8] text-lg whitespace-pre-line">
                  {{ selectedNotice.content }}
                </p>
              </div>
              
              <div class="mt-12 pt-8 border-t border-gray-50 flex items-center justify-between text-gray-400 text-sm">
                <span>TripPick과 함께 즐거운 여행 되세요.</span>
                <img src="/vite.svg" class="w-6 h-6 grayscale opacity-30" />
              </div>
            </div>
          </div>

          <!-- Placeholder -->
          <div v-else class="h-[600px] flex flex-col items-center justify-center bg-white rounded-3xl border border-dashed border-gray-200">
            <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mb-6">
              <Bell class="w-10 h-10 text-gray-200" />
            </div>
            <h3 class="text-lg font-bold text-gray-900 mb-2">공지사항을 선택해주세요</h3>
            <p class="text-gray-400 text-center">좌측 목록에서 궁금한 소식을 클릭하면<br/>상세 내용을 확인하실 수 있습니다.</p>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>