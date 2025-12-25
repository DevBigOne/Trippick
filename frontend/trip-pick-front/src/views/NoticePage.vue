<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import {
  Bell, Pin, Calendar, ChevronRight, Search, TrendingUp,
  AlertCircle, Sparkles, Megaphone, ChevronLeft, ChevronDown, Info, User, Eye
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
    if (currentPage.value === 1) {
      const pinnedRes = await axios.get("/api/notices/pinned");
      pinnedNotices.value = pinnedRes.data;
    }

    const res = await axios.get("/api/notices", {
      params: {
        keyword: searchQuery.value,
        page: currentPage.value,
        limit: limit,
        category: selectedCategory.value === "전체" ? null : selectedCategory.value
      }
    });
    
    notices.value = res.data.notices.filter((n: any) => !n.isPinned);
    totalPages.value = res.data.totalPages;

    // 만약 선택된 공지가 없다면 첫 번째 공지(고정 혹은 일반)를 자동으로 선택
    if (!selectedNotice.value && (pinnedNotices.value.length > 0 || notices.value.length > 0)) {
      const firstNotice = pinnedNotices.value.length > 0 ? pinnedNotices.value[0] : notices.value[0];
      fetchDetail(firstNotice.id);
    }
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

onMounted(() => {
  loadNotices();
});

watch(selectedCategory, () => {
  currentPage.value = 1;
  loadNotices();
});
</script>

<template>
  <div class="max-w-[1600px] mx-auto px-6 sm:px-10 lg:px-16 py-16">
    <!-- Header -->
    <div class="text-center mb-16 fade-in-up">
      <span class="inline-block py-1 px-3 rounded-full bg-blue-50 text-blue-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-4 shadow-sm border border-blue-100">
        Notice & News
      </span>
      <h1 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tighter">공지사항</h1>
      <p class="text-lg text-slate-600 font-medium max-w-2xl mx-auto break-keep">
        TripPick의 새로운 소식과 업데이트 정보를 확인하세요
      </p>
    </div>

    <!-- 검색 및 카테고리 탭 -->
    <div class="mb-12">
      <div class="bg-white rounded-3xl shadow-sm border border-slate-200 p-8">
        <div class="flex flex-col lg:flex-row gap-6 items-center">
          <!-- 카테고리 탭 -->
          <div class="flex flex-wrap gap-2 flex-1">
            <button
              v-for="cat in categories"
              :key="cat"
              @click="selectedCategory = cat"
              class="px-6 py-2.5 rounded-full text-sm font-bold transition-all duration-300"
              :class="selectedCategory === cat 
                ? 'bg-slate-900 text-white shadow-lg shadow-slate-200' 
                : 'bg-slate-50 text-slate-500 hover:bg-slate-100 hover:text-slate-900 border border-slate-100'"
            >
              {{ cat }}
            </button>
          </div>

          <!-- 검색바 -->
          <div class="relative w-full lg:w-[400px] group">
            <Search class="absolute left-5 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400 group-focus-within:text-blue-500 transition-colors" />
            <input 
              v-model="searchQuery"
              @keyup.enter="handleSearch"
              type="text" 
              placeholder="궁금한 내용을 검색해보세요" 
              class="w-full pl-14 pr-24 py-4 bg-slate-50 border border-transparent rounded-2xl focus:bg-white focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 outline-none transition-all text-slate-900 font-bold shadow-inner"
            />
            <button 
              @click="handleSearch"
              class="absolute right-2 top-1/2 -translate-y-1/2 px-5 py-2 bg-slate-900 text-white text-xs font-black rounded-xl hover:bg-slate-800 transition-all shadow-md active:scale-95"
            >
              검색
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 메인 레이아웃 -->
    <div class="grid grid-cols-1 lg:grid-cols-12 gap-10">
      
      <!-- 공지 목록 (사이드바 스타일) -->
      <div class="lg:col-span-4 space-y-6">
        <!-- 중요 공지 -->
        <div v-if="currentPage === 1 && pinnedNotices.length > 0" class="space-y-3">
          <div class="flex items-center gap-2 px-2">
            <Pin class="w-4 h-4 text-blue-600" />
            <span class="text-xs font-black text-slate-400 uppercase tracking-widest">Important</span>
          </div>
          <div 
            v-for="notice in pinnedNotices" 
            :key="'pinned-'+notice.id"
            @click="fetchDetail(notice.id)"
            class="group bg-blue-50/50 border border-blue-100 rounded-2xl p-6 cursor-pointer transition-all duration-300 hover:shadow-xl hover:bg-white hover:border-blue-200"
            :class="{'ring-2 ring-blue-500 border-transparent bg-white shadow-xl scale-[1.02]': selectedNotice?.id === notice.id}"
          >
            <div class="flex items-start justify-between gap-4 mb-4">
              <span class="px-2.5 py-1 rounded-lg bg-white border border-blue-100 text-blue-600 text-[10px] font-black uppercase tracking-wider">
                {{ notice.category }}
              </span>
              <span class="text-[10px] font-black text-blue-400">PINNED</span>
            </div>
            <h4 class="text-lg font-bold text-slate-900 leading-tight group-hover:text-blue-600 transition-colors mb-3">{{ notice.title }}</h4>
            <div class="flex items-center gap-4 text-xs font-bold text-slate-400">
              <span class="flex items-center gap-1"><Calendar class="w-3.5 h-3.5" /> {{ formatDate(notice.createdAt) }}</span>
              <span class="flex items-center gap-1"><Eye class="w-3.5 h-3.5" /> {{ notice.viewCount }}</span>
            </div>
          </div>
        </div>

        <!-- 일반 공지 -->
        <div class="space-y-3">
          <div class="flex items-center gap-2 px-2">
            <Bell class="w-4 h-4 text-slate-400" />
            <span class="text-xs font-black text-slate-400 uppercase tracking-widest">General</span>
          </div>
          <div 
            v-for="notice in notices" 
            :key="notice.id"
            @click="fetchDetail(notice.id)"
            class="group bg-white border border-slate-100 rounded-2xl p-6 cursor-pointer transition-all duration-300 hover:shadow-xl hover:border-blue-100"
            :class="{'ring-2 ring-blue-500 border-transparent shadow-xl scale-[1.02]': selectedNotice?.id === notice.id}"
          >
            <div class="flex items-center gap-2 mb-4">
              <span class="px-2.5 py-1 rounded-md text-[10px] font-black border uppercase tracking-wider" :class="getCategoryStyles(notice.category)">
                {{ notice.category }}
              </span>
            </div>
            <h4 class="text-lg font-bold text-slate-900 leading-tight group-hover:text-blue-600 transition-colors mb-3 line-clamp-2">{{ notice.title }}</h4>
            <div class="flex items-center gap-4 text-xs font-bold text-slate-400">
              <span>{{ formatDate(notice.createdAt) }}</span>
              <div class="w-1 h-1 rounded-full bg-slate-200"></div>
              <span class="flex items-center gap-1"><Eye class="w-3.5 h-3.5" /> {{ notice.viewCount }}</span>
            </div>
          </div>

          <!-- 목록 비었을 때 -->
          <div v-if="notices.length === 0 && !isLoading" class="py-24 text-center bg-white rounded-3xl border border-dashed border-slate-200">
            <Search class="w-12 h-12 text-slate-200 mx-auto mb-4" />
            <p class="text-slate-400 font-bold">검색 결과가 없습니다.</p>
          </div>
        </div>

        <!-- 페이지네이션 -->
        <div v-if="totalPages > 1" class="flex items-center justify-center gap-2 pt-8">
          <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="p-3 rounded-2xl bg-white border border-slate-200 text-slate-400 disabled:opacity-20 hover:bg-slate-50 transition-all">
            <ChevronLeft class="w-5 h-5" />
          </button>
          <div class="flex gap-1.5">
            <button 
              v-for="p in totalPages" :key="p"
              @click="changePage(p)"
              class="w-11 h-11 rounded-2xl text-sm font-black transition-all"
              :class="p === currentPage ? 'bg-slate-900 text-white shadow-xl shadow-slate-200' : 'bg-white border border-slate-200 text-slate-500 hover:bg-slate-50'"
            >
              {{ p }}
            </button>
          </div>
          <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="p-3 rounded-2xl bg-white border border-slate-200 text-slate-400 disabled:opacity-20 hover:bg-slate-50 transition-all">
            <ChevronRight class="w-5 h-5" />
          </button>
        </div>
      </div>

      <!-- 공지 상세 (우측 메인) -->
      <div class="lg:col-span-8">
        <transition name="fade" mode="out-in">
          <div v-if="selectedNotice" :key="selectedNotice.id" class="bg-white rounded-[2.5rem] border border-slate-100 shadow-2xl shadow-slate-200/50 overflow-hidden sticky top-28 transform-gpu">
            <div class="p-10 lg:p-14 border-b border-slate-50">
              <div class="flex items-center gap-3 mb-8">
                <span class="px-4 py-1.5 rounded-full text-[11px] font-black border uppercase tracking-widest" :class="getCategoryStyles(selectedNotice.category)">
                  {{ selectedNotice.category }}
                </span>
                <span class="text-xs text-slate-400 font-bold tracking-tight">{{ formatDate(selectedNotice.createdAt) }}</span>
                <div v-if="selectedNotice.isPinned" class="ml-auto flex items-center gap-2 px-4 py-1.5 bg-blue-50 text-blue-600 rounded-full text-[10px] font-black uppercase tracking-wider shadow-sm">
                  <Pin class="w-3.5 h-3.5" /> Important
                </div>
              </div>
              
              <h2 class="text-4xl lg:text-5xl font-black text-slate-900 leading-tight mb-10 tracking-tighter break-keep">
                {{ selectedNotice.title }}
              </h2>

              <div class="flex items-center justify-between">
                <div class="flex items-center gap-4">
                  <div class="w-14 h-14 rounded-2xl bg-slate-900 flex items-center justify-center text-white shadow-xl border border-white/10">
                    <User class="w-7 h-7" />
                  </div>
                  <div>
                    <p class="text-base font-black text-slate-900 leading-none mb-1.5">{{ selectedNotice.authorNickname || 'TripPick Admin' }}</p>
                    <p class="text-xs text-slate-400 font-bold uppercase tracking-widest">Official Support Team</p>
                  </div>
                </div>
                <div class="flex items-center gap-3 bg-slate-50 px-5 py-2.5 rounded-2xl border border-slate-100 shadow-inner">
                  <div class="flex flex-col items-center">
                    <span class="text-[10px] font-black text-slate-400 uppercase">Views</span>
                    <span class="text-sm font-black text-slate-900">{{ selectedNotice.viewCount.toLocaleString() }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="p-10 lg:p-14">
              <div class="prose prose-slate max-w-none">
                <div class="text-slate-700 leading-relaxed text-lg lg:text-xl font-medium whitespace-pre-line break-keep">
                  {{ selectedNotice.content }}
                </div>
              </div>
              
              <div class="mt-20 pt-10 border-t border-slate-50 flex items-center justify-between">
                <p class="text-slate-400 text-sm font-bold">TripPick 고객지원팀은 항상 여러분의 여행을 응원합니다.</p>
                <div class="flex items-center gap-2 opacity-20 grayscale">
                   <h3 class="text-xl font-black tracking-tighter">TripPick</h3>
                </div>
              </div>
            </div>
          </div>

          <!-- Placeholder -->
          <div v-else class="h-[700px] flex flex-col items-center justify-center bg-white rounded-[2.5rem] border-2 border-dashed border-slate-100">
            <div class="w-24 h-24 bg-slate-50 rounded-full flex items-center justify-center mb-8 shadow-inner">
              <Bell class="w-10 h-10 text-slate-200" />
            </div>
            <h3 class="text-2xl font-black text-slate-900 mb-3 tracking-tight">공지사항을 선택해주세요</h3>
            <p class="text-slate-500 font-medium text-center leading-relaxed">
              좌측 목록에서 궁금한 소식을 클릭하면<br/>상세 내용을 확인하실 수 있습니다.
            </p>
          </div>
        </transition>
      </div>

    </div>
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

.fade-enter-active, .fade-leave-active {
  transition: all 0.3s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
