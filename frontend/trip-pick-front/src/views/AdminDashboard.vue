<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { 
  Users as UsersIcon, Database as DatabaseIcon, Search as SearchIcon, 
  RefreshCcw as RefreshIcon, ChevronLeft as ChevronLeftIcon, ChevronRight as ChevronRightIcon,
  ChevronsLeft as ChevronsLeftIcon, ChevronsRight as ChevronsRightIcon,
  Shield as ShieldIcon, ShieldCheck as ShieldCheckIcon, ChevronDown as ChevronDownIcon,
  Bell as BellIcon, Plus as PlusIcon, Pin as PinIcon, Edit as EditIcon, Trash as TrashIcon,
  Check as CheckIcon, UserCog, AlertTriangle, MessageSquare, UserMinus, Cpu
} from 'lucide-vue-next';
import Modal from '@/components/Modal.vue';
import ConfirmModal from '@/components/ConfirmModal.vue';
import { useNotificationStore } from '@/stores/notification';
import { 
  syncTourApi, fetchAllUsers, fetchUserStats, updateUserStatus, 
  updateUserRole, updateUserNickname, createNotice, updateNotice, deleteNotice 
} from '@/api/admin';
import axios from 'axios';
import { useClickOutside } from '@/composables/useClickOutside';

const currentTab = ref('users');
const isSyncing = ref(false);
const isSavingKey = ref(false);
const isLoading = ref(false);
const serviceKey = ref('');
const aiApiKey = ref('');
const notificationStore = useNotificationStore();

// 권한 필터 드롭다운
const isFilterOpen = ref(false);
const filterRef = ref<HTMLElement | null>(null);
useClickOutside(filterRef, () => { isFilterOpen.value = false; });

const roleOptions = [
  { label: "전체 권한", value: "" },
  { label: "일반 사용자", value: "ROLE_USER" },
  { label: "관리자", value: "ROLE_ADMIN" },
];

const currentFilterLabel = computed(() => {
  return roleOptions.find(opt => opt.value === filterRole.value)?.label || "전체 권한";
});

const selectFilter = (val: string) => {
  filterRole.value = val;
  isFilterOpen.value = false;
  handleFilterChange();
};

const isRoleModalOpen = ref(false);
const isNicknameModalOpen = ref(false);
const isReportDetailsOpen = ref(false);
const selectedUser = ref<any>(null);
const newRole = ref('');
const newNickname = ref('');
const reportDetails = ref<any[]>([]);

const users = ref<any[]>([]);
const stats = ref({ total: 0, active: 0, suspended: 0, dormant: 0 });
const currentPage = ref(1);
const totalPages = ref(1);
const limit = 10;
const filterRole = ref('');
const searchKeyword = ref('');

const reportedUsers = ref<any[]>([]);
const reportPage = ref(1);
const reportTotalPages = ref(1);
const reportTotalCount = ref(0);

const visiblePages = computed(() => {
  const range = 5;
  const total = totalPages.value;
  const currentBlock = Math.ceil(currentPage.value / range);
  const start = (currentBlock - 1) * range + 1;
  const end = Math.min(start + range - 1, total);
  const pages = [];
  for (let i = start; i <= end; i++) { if (i >= 1 && i <= total) pages.push(i); }
  return pages;
});

const visibleReportPages = computed(() => {
  const range = 5;
  const total = reportTotalPages.value;
  const currentBlock = Math.ceil(reportPage.value / range);
  const start = (currentBlock - 1) * range + 1;
  const end = Math.min(start + range - 1, total);
  const pages = [];
  for (let i = start; i <= end; i++) { if (i >= 1 && i <= total) pages.push(i); }
  return pages;
});

const visibleNoticePages = computed(() => {
  const range = 5;
  const total = noticeTotalPages.value;
  const currentBlock = Math.ceil(noticePage.value / range);
  const start = (currentBlock - 1) * range + 1;
  const end = Math.min(start + range - 1, total);
  const pages = [];
  for (let i = start; i <= end; i++) { if (i >= 1 && i <= total) pages.push(i); }
  return pages;
});

const notices = ref<any[]>([]);
const isNoticeModalOpen = ref(false);
const editingNotice = ref<any>(null);
const noticePage = ref(1);
const noticeTotalPages = ref(1);
const noticeForm = ref({ title: '', content: '', category: '안내', isPinned: false });

const isNoticeCategoryOpen = ref(false);
const noticeCategoryRef = ref<HTMLElement | null>(null);
useClickOutside(noticeCategoryRef, () => { isNoticeCategoryOpen.value = false; });

const noticeCategories = ["안내", "이벤트", "긴급", "점검", "업데이트"];

const selectNoticeCategory = (cat: string) => {
  noticeForm.value.category = cat;
  isNoticeCategoryOpen.value = false;
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-';
  const date = new Date(dateStr);
  return `${date.getFullYear()}.${String(date.getMonth() + 1).padStart(2, '0')}.${String(date.getDate()).padStart(2, '0')}`;
};

const loadStats = async () => { try { stats.value = await fetchUserStats(); } catch (error) { console.error(error); } };
const loadUsers = async () => {
  isLoading.value = true;
  try {
    const data = await fetchAllUsers({ role: filterRole.value, keyword: searchKeyword.value, page: currentPage.value, limit });
    users.value = data.users || [];
    totalPages.value = data.totalPages || 1;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};
const loadNotices = async () => {
  isLoading.value = true;
  try {
    const response = await axios.get(`/api/admin/notices?page=${noticePage.value}&limit=10`);
    notices.value = response.data.notices || [];
    noticeTotalPages.value = response.data.totalPages || 1;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};
const loadReports = async () => {
  isLoading.value = true;
  try {
    const response = await axios.get(`/api/admin/reports/summary?page=${reportPage.value}&limit=10`);
    reportedUsers.value = response.data.reports || [];
    reportTotalPages.value = response.data.totalPages || 1;
    reportTotalCount.value = response.data.totalCount || 0;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};

const loadAll = () => { 
  if (currentTab.value === 'users') { loadStats(); loadUsers(); }
  else if (currentTab.value === 'notices') loadNotices();
  else if (currentTab.value === 'reports') { loadStats(); loadReports(); }
};

const handleSearch = () => { currentPage.value = 1; loadUsers(); };
const handleFilterChange = () => { currentPage.value = 1; loadUsers(); };
const changePage = (page: number) => { if (page < 1 || page > totalPages.value) return; currentPage.value = page; loadUsers(); };
const changeNoticePage = (page: number) => { if (page < 1 || page > noticeTotalPages.value) return; noticePage.value = page; loadNotices(); };
const changeReportPage = (page: number) => { if (page < 1 || page > reportTotalPages.value) return; reportPage.value = page; loadReports(); };

const confirmState = ref({ isOpen: false, title: '', message: '', type: 'info' as any, onConfirm: () => {} });
const openConfirm = (title: string, message: string, type: any, callback: () => void) => { confirmState.value = { isOpen: true, title, message, type, onConfirm: callback }; };
const handleConfirmAction = () => { confirmState.value.onConfirm(); confirmState.value.isOpen = false; };

const handleStatusChange = (userId: number, status: string) => {
  openConfirm('상태 변경', `정말 변경하시겠습니까?`, 'warning', async () => {
    try { await updateUserStatus(userId, status); notificationStore.show('성공', `변경 완료`, 'success'); loadAll(); } catch { notificationStore.show('실패', '오류 발생', 'error'); }
  });
};

const handleForceDelete = (userId: number, nickname: string) => {
  openConfirm('강제 탈퇴', `'${nickname}' 사용자를 강제 탈퇴시키겠습니까?`, 'danger', async () => {
    try { await axios.delete(`/api/admin/users/${userId}`); notificationStore.show('완료', '탈퇴 처리되었습니다.', 'success'); loadAll(); } catch { notificationStore.show('실패', '오류 발생', 'error'); }
  });
};

const openRoleModal = (user: any) => { selectedUser.value = user; newRole.value = user.role; isRoleModalOpen.value = true; };
const confirmRoleChange = async () => {
  try { await updateUserRole(selectedUser.value.id, newRole.value); notificationStore.show('성공', '변경 완료', 'success'); isRoleModalOpen.value = false; loadAll(); } catch { notificationStore.show('실패', '오류 발생', 'error'); }
};

const openNicknameModal = (user: any) => { selectedUser.value = user; newNickname.value = user.nickname; isNicknameModalOpen.value = true; };
const confirmNicknameChange = async () => {
  try { await updateUserNickname(selectedUser.value.id, newNickname.value); notificationStore.show('성공', '변경 완료', 'success'); isNicknameModalOpen.value = false; loadAll(); } catch { notificationStore.show('실패', '오류 발생', 'error'); }
};

const openReportDetails = async (user: any) => {
  selectedUser.value = user;
  try { const response = await axios.get(`/api/reports/user/${user.userId}`); reportDetails.value = response.data; isReportDetailsOpen.value = true; } catch { notificationStore.show('실패', '로드 실패', 'error'); }
};

const openNoticeModal = (notice: any = null) => {
  if (notice) { editingNotice.value = notice; noticeForm.value = { title: notice.title, content: notice.content, category: notice.category, isPinned: notice.isPinned }; } 
  else { editingNotice.value = null; noticeForm.value = { title: '', content: '', category: '안내', isPinned: false }; }
  isNoticeModalOpen.value = true;
};
const saveNotice = async () => {
  if (!noticeForm.value.title.trim() || !noticeForm.value.content.trim()) {
    notificationStore.show('경고', '제목과 내용을 모두 입력해주세요.', 'error');
    return;
  }
  try {
    if (editingNotice.value) await updateNotice(editingNotice.value.id, noticeForm.value);
    else await createNotice(noticeForm.value);
    notificationStore.show('성공', '저장 완료', 'success'); isNoticeModalOpen.value = false; loadNotices();
  } catch { notificationStore.show('실패', '저장 오류', 'error'); }
};
const handleDeleteNotice = (id: number) => { openConfirm('삭제', '삭제하시겠습니까?', 'danger', async () => { try { await deleteNotice(id); notificationStore.show('성공', '삭제 완료', 'success'); loadNotices(); } catch { notificationStore.show('실패', '오류', 'error'); } }); };

const handleSync = async () => { if (!serviceKey.value) return; openConfirm('동기화', '시작하시겠습니까?', 'warning', async () => { isSyncing.value = true; try { await syncTourApi(serviceKey.value); notificationStore.show('성공', '작업 시작됨', 'success'); serviceKey.value = ''; } finally { isSyncing.value = false; } }); };

const updateAiApiKey = async () => {
  if (!aiApiKey.value) return;
  openConfirm('AI 설정', 'API 키를 업데이트하시겠습니까?', 'warning', async () => {
    isSavingKey.value = true;
    try {
      await axios.post('/api/admin/config/ai-key', { apiKey: aiApiKey.value });
      notificationStore.show('성공', 'AI API 키가 설정되었습니다.', 'success');
      aiApiKey.value = '';
    } catch (error) {
      notificationStore.show('실패', '설정 중 오류가 발생했습니다.', 'error');
    } finally {
      isSavingKey.value = false;
    }
  });
};

onMounted(() => { loadAll(); });
watch(currentTab, () => { 
  // 탭 변경 시 민감 정보 초기화
  serviceKey.value = '';
  aiApiKey.value = '';
  loadAll(); 
});
</script>

<template>
  <div class="min-h-screen bg-slate-50 pb-24 pt-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-[1600px] mx-auto">
      <!-- Header -->
      <div class="flex flex-col lg:flex-row justify-between items-start lg:items-end mb-12 gap-6">
        <div>
          <span class="inline-block py-1 px-3 rounded-full bg-slate-900 text-white text-[10px] font-bold tracking-[0.2em] uppercase mb-4 shadow-md">Admin Console</span>
          <h1 class="text-4xl md:text-5xl font-black text-slate-900 tracking-tighter">관리자 대시보드</h1>
        </div>
        <div class="flex bg-white rounded-2xl p-1.5 shadow-sm border border-slate-100 ring-1 ring-black/5 flex-wrap">
          <button v-for="tab in [{id:'users', label:'사용자'}, {id:'notices', label:'공지사항'}, {id:'reports', label:'신고 관리'}, {id:'data', label:'데이터'}]" :key="tab.id" @click="currentTab = tab.id" :class="['px-6 py-3 rounded-xl text-sm font-black transition-all', currentTab === tab.id ? 'bg-slate-900 text-white shadow-lg' : 'text-slate-500 hover:bg-slate-50']">
            {{ tab.label }}
          </button>
        </div>
      </div>

      <!-- 1. 사용자 관리 -->
      <div v-if="currentTab === 'users'" class="space-y-10 fade-in">
        <div class="flex justify-between items-end mb-2 px-2">
          <h2 class="text-2xl font-black text-slate-900 tracking-tight">사용자 목록</h2>
        </div>
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div v-for="(val, label) in { '전체 사용자': stats.total, '활성 사용자': stats.active, '정지 사용자': stats.suspended, '휴면 사용자': stats.dormant }" :key="label" class="bg-white p-10 rounded-[2.5rem] border border-slate-100 shadow-sm transition-all hover:shadow-2xl">
            <span class="text-[11px] font-black text-slate-400 uppercase tracking-[0.2em] mb-6 block">{{ label }}</span>
            <div class="text-5xl md:text-6xl font-black text-slate-900 tracking-tighter">{{ val.toLocaleString() }}</div>
          </div>
        </div>
        <!-- Search & Table (동일) -->
        <div class="bg-white p-8 rounded-[2rem] shadow-sm border border-slate-100 flex flex-col lg:flex-row gap-6 items-center">
          
          <!-- Role Filter Dropdown -->
          <div class="relative min-w-[160px]" ref="filterRef">
            <button 
              @click="isFilterOpen = !isFilterOpen"
              class="w-full h-16 px-6 bg-slate-50 border border-transparent rounded-2xl flex items-center justify-between hover:bg-white hover:border-slate-200 transition-all focus:ring-4 focus:ring-blue-500/10 font-bold text-slate-700 shadow-inner"
            >
              <span>{{ currentFilterLabel }}</span>
              <ChevronDownIcon class="w-5 h-5 text-slate-400 transition-transform duration-300" :class="{'rotate-180': isFilterOpen}" />
            </button>

            <transition
              enter-active-class="transition duration-200 ease-out"
              enter-from-class="transform scale-95 opacity-0"
              enter-to-class="transform scale-100 opacity-100"
              leave-active-class="transition duration-150 ease-in"
              leave-from-class="transform scale-100 opacity-100"
              leave-to-class="transform scale-95 opacity-0"
            >
              <div v-if="isFilterOpen" class="absolute left-0 mt-2 w-full bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-50">
                <button
                  v-for="opt in roleOptions"
                  :key="opt.value"
                  @click="selectFilter(opt.value)"
                  class="w-full px-5 py-3 text-left text-sm font-bold flex items-center justify-between hover:bg-slate-50 transition-colors text-slate-600"
                  :class="{'text-blue-600 bg-blue-50': filterRole === opt.value}"
                >
                  {{ opt.label }}
                  <CheckIcon v-if="filterRole === opt.value" class="w-4 h-4" />
                </button>
              </div>
            </transition>
          </div>

          <div class="relative flex-1 w-full group">
            <SearchIcon class="absolute left-6 top-1/2 -translate-y-1/2 w-6 h-6 text-slate-400" />
            <input v-model="searchKeyword" @keyup.enter="handleSearch" type="text" placeholder="아이디 또는 닉네임 검색..." class="w-full pl-16 pr-32 h-16 text-lg bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white transition-all font-bold text-slate-900 shadow-inner" />
            <button @click="handleSearch" class="absolute right-3 top-1/2 -translate-y-1/2 px-8 h-11 bg-slate-900 text-white text-sm font-black rounded-xl hover:bg-slate-800 transition-all">조회</button>
          </div>
          <button @click="loadAll" class="h-16 w-16 flex items-center justify-center text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-2xl transition-all bg-slate-50 shadow-inner group"><RefreshIcon class="w-7 h-7" :class="{'animate-spin text-blue-600': isLoading}" /></button>
        </div>
        <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden">
          <div class="overflow-x-auto"><table class="w-full text-left border-collapse table-fixed">
            <thead><tr class="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-[0.2em] font-black border-b border-slate-100"><th class="px-8 py-6 w-[100px]">ID</th><th class="px-8 py-6 w-[320px]">User Info</th><th class="px-8 py-6 min-w-[240px]">Email</th><th class="px-8 py-6 w-[150px]">Role</th><th class="px-8 py-6 w-[150px]">Status</th><th class="px-8 py-6 w-[280px] text-center">Actions</th></tr></thead>
            <tbody class="divide-y divide-slate-50">
              <tr v-for="user in users" :key="user.id" class="hover:bg-slate-50/50 transition-colors h-[90px]">
                <td class="px-8 py-4 text-base font-mono font-bold text-slate-300">#{{ user.id }}</td>
                <td class="px-8 py-4">
                  <div class="flex items-center gap-4 truncate">
                    <img v-if="user.profileImage" :src="user.profileImage" class="w-12 h-12 rounded-xl object-cover bg-slate-100" alt="Profile" />
                    <div v-else class="w-12 h-12 rounded-xl bg-slate-100 flex items-center justify-center text-slate-400">
                      <UserCog class="w-6 h-6" />
                    </div>
                    <div class="flex flex-col truncate">
                      <div class="flex items-center gap-2 group/nick">
                        <span class="text-lg font-black text-slate-900 truncate">{{ user.nickname }}</span>
                        <button v-if="user.role !== 'ROLE_ADMIN'" @click="openNicknameModal(user)" class="p-1 text-slate-300 hover:text-blue-600 transition-colors">
                          <EditIcon class="w-3.5 h-3.5" />
                        </button>
                      </div>
                      <span class="text-sm font-bold text-slate-400">@{{ user.username }}</span>
                    </div></div></td>
                <td class="px-8 py-4 font-bold text-slate-600 truncate">{{ user.email }}</td>
                <td class="px-8 py-4"><span class="px-3 py-1 rounded-lg text-[10px] font-black uppercase tracking-wider shadow-sm" :class="user.role === 'ROLE_ADMIN' ? 'bg-slate-900 text-white' : 'bg-blue-50 text-blue-600 border border-blue-100'">{{ user.role === 'ROLE_ADMIN' ? 'ADMIN' : 'USER' }}</span></td>
                <td class="px-8 py-4"><span class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full text-[10px] font-black border shadow-sm" :class="user.status === 'ACTIVE' ? 'bg-green-50 text-green-600 border-green-100' : 'bg-red-50 text-red-600 border-red-100'"><span class="w-1.5 h-1.5 rounded-full animate-pulse" :class="user.status === 'ACTIVE' ? 'bg-green-500' : 'bg-red-500'"></span>{{ user.status }}</span></td>
                <td class="px-8 py-4"><div class="flex items-center justify-center gap-3"><button @click="openRoleModal(user)" class="text-xs font-black px-5 py-2.5 rounded-xl bg-slate-900 text-white hover:bg-slate-800 transition-all shadow-sm">권한</button><button @click="handleStatusChange(user.id, user.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE')" class="text-xs font-black px-5 py-2.5 rounded-xl border transition-all" :class="user.status === 'ACTIVE' ? 'text-red-600 border-red-100 hover:bg-red-600 hover:text-white' : 'text-green-600 border-green-100 hover:bg-green-600 hover:text-white'">{{ user.status === 'ACTIVE' ? '정지' : '해제' }}</button></div></td>
              </tr>
            </tbody>
          </table></div>
          <div class="p-10 bg-slate-50/30 border-t border-slate-100 flex justify-center items-center gap-2">
            <button @click="changePage(1)" :disabled="currentPage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsLeftIcon class="w-5 h-5" /></button>
            <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronLeftIcon class="w-5 h-5" /></button>
            
            <button v-for="p in visiblePages" :key="p" @click="changePage(p)" class="w-11 h-11 rounded-xl text-sm font-black transition-all border" :class="p === currentPage ? 'bg-slate-900 text-white border-slate-900' : 'bg-white text-slate-500 hover:bg-slate-50 border-slate-100'">{{ p }}</button>
            
            <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronRightIcon class="w-5 h-5" /></button>
            <button @click="changePage(totalPages)" :disabled="currentPage === totalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsRightIcon class="w-5 h-5" /></button>
          </div>
        </div>
      </div>

      <!-- 2. 공지사항 관리 -->
      <div v-if="currentTab === 'notices'" class="space-y-10 fade-in">
        <div class="flex justify-between items-center bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100">
          <div class="flex items-center gap-5">
            <div class="p-4 bg-slate-900 rounded-2xl text-white shadow-xl"><BellIcon class="w-8 h-8" /></div>
            <div><span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">Notice System</span><h2 class="text-3xl font-black text-slate-900 tracking-tight">공지사항 관리</h2></div>
          </div>
          <button @click="openNoticeModal()" class="flex items-center gap-2.5 px-8 py-4 bg-slate-900 text-white text-base font-black rounded-2xl hover:bg-slate-800 transition-all shadow-xl shadow-slate-200"><PlusIcon class="w-5 h-5 text-blue-400" /> 공지글 작성</button>
        </div>
        <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden">
          <div class="overflow-x-auto"><table class="w-full text-left border-collapse table-fixed">
            <thead><tr class="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-[0.2em] font-black border-b border-slate-100"><th class="px-8 py-6 w-[100px]">ID</th><th class="px-8 py-6 w-[150px]">Category</th><th class="px-8 py-6">Title</th><th class="px-8 py-6 w-[180px]">Author</th><th class="px-8 py-6 w-[200px]">Date</th><th class="px-8 py-6 w-[180px] text-center">Actions</th></tr></thead>
            <tbody class="divide-y divide-slate-50">
              <tr v-for="notice in notices" :key="notice.id" class="hover:bg-slate-50/50 transition-colors h-[90px]" :class="{'bg-blue-50/10': notice.isPinned}">
                <td class="px-8 py-4 text-base font-mono font-bold text-slate-300">#{{ notice.id }}</td>
                <td class="px-8 py-4"><span class="px-3 py-1 rounded-lg text-[10px] font-black tracking-wider uppercase shadow-sm" :class="{ 'bg-red-100 text-red-700': notice.category === '긴급', 'bg-blue-100 text-blue-700': notice.category === '안내', 'bg-green-100 text-green-700': notice.category === '이벤트', 'bg-slate-100 text-slate-700': !['긴급','안내','이벤트'].includes(notice.category) }">{{ notice.category }}</span></td>
                <td class="px-8 py-4"><div class="flex items-center gap-3 truncate"><PinIcon v-if="notice.isPinned" class="w-4 h-4 text-blue-600 flex-shrink-0 animate-bounce" /><span class="text-lg font-black text-slate-900 truncate">{{ notice.title }}</span></div></td>
                <td class="px-8 py-4 font-bold text-slate-600">{{ notice.authorNickname }}</td>
                <td class="px-8 py-4 text-sm font-bold text-slate-400">{{ formatDate(notice.createdAt) }}</td>
                <td class="px-8 py-4"><div class="flex items-center justify-center gap-3"><button @click="openNoticeModal(notice)" class="p-3 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-xl transition-all border border-transparent hover:border-blue-100"><EditIcon class="w-5 h-5" /></button><button @click="handleDeleteNotice(notice.id)" class="p-3 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-xl transition-all border border-transparent hover:border-red-100"><TrashIcon class="w-5 h-5" /></button></div></td>
              </tr>
            </tbody>
          </table></div>
          <div class="p-10 bg-slate-50/30 border-t border-slate-100 flex items-center justify-center gap-2">
            <button @click="changeNoticePage(1)" :disabled="noticePage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsLeftIcon class="w-5 h-5" /></button>
            <button @click="changeNoticePage(noticePage - 1)" :disabled="noticePage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronLeftIcon class="w-5 h-5" /></button>

            <button v-for="p in visibleNoticePages" :key="p" @click="changeNoticePage(p)" class="w-11 h-11 rounded-xl text-sm font-black transition-all border" :class="p === noticePage ? 'bg-slate-900 text-white border-slate-900' : 'bg-white text-slate-500 hover:bg-slate-50 border-slate-100'">{{ p }}</button>
            
            <button @click="changeNoticePage(noticePage + 1)" :disabled="noticePage === noticeTotalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronRightIcon class="w-5 h-5" /></button>
            <button @click="changeNoticePage(noticeTotalPages)" :disabled="noticePage === noticeTotalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsRightIcon class="w-5 h-5" /></button>
          </div>
        </div>
      </div>

      <!-- 3. 신고 관리 -->
      <div v-if="currentTab === 'reports'" class="space-y-10 fade-in">
        <!-- 상단 통계 카드 (사용자 페이지 스타일 적용) -->
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div class="bg-white p-10 rounded-[2.5rem] border border-slate-100 shadow-sm transition-all hover:shadow-2xl">
            <span class="text-[11px] font-black text-slate-400 uppercase tracking-[0.2em] mb-6 block">경고 사용자 (신고 접수)</span>
            <div class="text-5xl md:text-6xl font-black text-red-600 tracking-tighter">{{ reportTotalCount.toLocaleString() }}</div>
          </div>
          <div class="bg-white p-10 rounded-[2.5rem] border border-slate-100 shadow-sm transition-all hover:shadow-2xl">
            <span class="text-[11px] font-black text-slate-400 uppercase tracking-[0.2em] mb-6 block">활동 정지 사용자</span>
            <div class="text-5xl md:text-6xl font-black text-slate-900 tracking-tighter">{{ stats.suspended.toLocaleString() }}</div>
          </div>
        </div>

        <div class="bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100 flex justify-between items-center">
          <div class="flex items-center gap-5">
            <div class="p-4 bg-red-600 rounded-2xl text-white shadow-xl shadow-red-100"><AlertTriangle class="w-8 h-8" /></div>
            <div>
              <span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">Safety Center</span>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">커뮤니티 신고 관리</h2>
            </div>
          </div>
          <button @click="loadReports" class="p-4 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-2xl transition-all"><RefreshIcon class="w-6 h-6" :class="{'animate-spin': isLoading}" /></button>
        </div>
        <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden"><div class="overflow-x-auto"><table class="w-full text-left border-collapse">
          <thead><tr class="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-[0.2em] font-black border-b border-slate-100"><th class="px-8 py-6">Reported User</th><th class="px-8 py-6">누적 신고수</th><th class="px-8 py-6">최근 신고일</th><th class="px-8 py-6">상태</th><th class="px-8 py-6 text-center">Actions</th></tr></thead>
          <tbody class="divide-y divide-slate-50">
            <tr v-for="report in reportedUsers" :key="report.userId" class="hover:bg-slate-50/50 transition-colors h-[90px]">
              <td class="px-8 py-4">
                <div class="flex items-center gap-4">
                  <div class="w-10 h-10 rounded-lg bg-slate-50 flex items-center justify-center text-slate-300 text-xs font-bold border border-slate-100">#{{ report.userId }}</div>
                  <div class="flex flex-col">
                    <span class="text-base font-black text-slate-900 leading-none mb-1">{{ report.nickname }}</span>
                    <span class="text-xs font-bold text-slate-400">@{{ report.username }}</span>
                  </div>
                </div>
              </td>
              <td class="px-8 py-4"><div class="flex items-center gap-2"><span class="text-xl font-black text-red-600">{{ report.reportCount }}</span><span class="text-[10px] font-bold text-slate-400">건</span></div></td>
              <td class="px-8 py-4 font-bold text-slate-500">{{ formatDate(report.lastReportedAt) }}</td>
              <td class="px-8 py-4"><span class="px-3 py-1 rounded-lg text-[10px] font-black border" :class="report.status === 'ACTIVE' ? 'bg-green-50 text-green-600 border-green-100' : 'bg-red-50 text-red-600 border-red-100'">{{ report.status }}</span></td>
              <td class="px-8 py-4"><div class="flex items-center justify-center gap-3"><button @click="openReportDetails(report)" class="flex items-center gap-2 text-xs font-black px-5 py-2.5 rounded-xl border border-slate-200 hover:bg-slate-50 transition-all text-slate-900"><MessageSquare class="w-4 h-4" /> 사유</button><button @click="handleForceDelete(report.userId, report.nickname)" class="flex items-center gap-2 text-xs font-black px-5 py-2.5 rounded-xl bg-red-50 text-red-600 border border-red-100 hover:bg-red-600 hover:text-white transition-all"><UserMinus class="w-4 h-4" /> 탈퇴</button></div></td>
            </tr>
            <tr v-if="reportedUsers.length === 0"><td colspan="5" class="py-20 text-center text-slate-400 font-bold">접수된 신고가 없습니다.</td></tr>
          </tbody>
        </table></div>
          <div class="p-10 bg-slate-50/30 border-t border-slate-100 flex justify-center items-center gap-2">
            <button @click="changeReportPage(1)" :disabled="reportPage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsLeftIcon class="w-5 h-5" /></button>
            <button @click="changeReportPage(reportPage - 1)" :disabled="reportPage === 1" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronLeftIcon class="w-5 h-5" /></button>

            <button v-for="p in visibleReportPages" :key="p" @click="changeReportPage(p)" class="w-11 h-11 rounded-xl text-sm font-black transition-all border" :class="p === reportPage ? 'bg-slate-900 text-white border-slate-900' : 'bg-white text-slate-500 hover:bg-slate-50 border-slate-100'">{{ p }}</button>
            
            <button @click="changeReportPage(reportPage + 1)" :disabled="reportPage === reportTotalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronRightIcon class="w-5 h-5" /></button>
            <button @click="changeReportPage(reportTotalPages)" :disabled="reportPage === reportTotalPages" class="w-11 h-11 rounded-xl flex items-center justify-center border bg-white text-slate-400 hover:bg-slate-50 disabled:opacity-30"><ChevronsRightIcon class="w-5 h-5" /></button>
          </div>
        </div>
      </div>

      <!-- 4. 데이터 관리 -->
      <div v-if="currentTab === 'data'" class="grid grid-cols-1 md:grid-cols-2 gap-10 fade-in">
        <!-- 공공데이터 동기화 -->
        <div class="bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100">
          <div class="flex items-center mb-8">
            <div class="p-4 bg-slate-900 rounded-2xl text-white shadow-xl"><DatabaseIcon class="w-8 h-8" /></div>
            <div class="ml-5"><span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">Data Sync</span><h2 class="text-3xl font-black text-slate-900 tracking-tight">공공데이터 동기화</h2></div>
          </div>
          <p class="text-slate-500 mb-10 font-medium leading-relaxed">한국관광공사 TourAPI로부터 최신 데이터를 가져옵니다.</p>
          <div class="mb-10 space-y-3">
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Service Key</label>
            <input v-model="serviceKey" type="password" placeholder="API 키 입력" class="w-full px-6 py-5 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white outline-none font-bold text-slate-900 shadow-inner" />
          </div>
          <button @click="handleSync" :disabled="isSyncing || !serviceKey" class="w-full py-5 bg-slate-900 hover:bg-slate-800 text-white text-lg font-black rounded-2xl transition-all shadow-2xl disabled:bg-slate-100 disabled:text-slate-300">
            {{ isSyncing ? '동기화 중...' : '동기화 시작' }}
          </button>
        </div>

        <!-- AI 설정 -->
        <div class="bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100">
          <div class="flex items-center mb-8">
            <div class="p-4 bg-slate-900 rounded-2xl text-white shadow-xl"><Cpu class="w-8 h-8" /></div>
            <div class="ml-5"><span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">AI Config</span><h2 class="text-3xl font-black text-slate-900 tracking-tight">AI 모델 설정</h2></div>
          </div>
          <p class="text-slate-500 mb-10 font-medium leading-relaxed">여행 코스 추천에 사용할 AI 서비스의 API 키를 설정합니다.</p>
          <div class="mb-10 space-y-3">
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">OpenAI / GMS Key</label>
            <input v-model="aiApiKey" type="password" placeholder="sk-..." class="w-full px-6 py-5 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white outline-none font-bold text-slate-900 shadow-inner" />
          </div>
          <button @click="updateAiApiKey" :disabled="isSavingKey || !aiApiKey" class="w-full py-5 bg-slate-900 hover:bg-slate-800 text-white text-lg font-black rounded-2xl transition-all shadow-2xl disabled:bg-slate-100 disabled:text-slate-300">
            {{ isSavingKey ? '저장 중...' : '설정 저장' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 모달들 -->
    <Modal :isOpen="isRoleModalOpen" @close="isRoleModalOpen = false">
      <div class="p-10">
        <h3 class="text-3xl font-black text-slate-900 mb-10 tracking-tighter text-center">권한 등급 변경</h3>
        <div class="grid grid-cols-2 gap-6 mb-10">
          <button @click="newRole = 'ROLE_USER'" class="flex flex-col items-center gap-3 p-8 rounded-3xl border-2 transition-all" :class="newRole === 'ROLE_USER' ? 'border-blue-500 bg-blue-50 text-blue-600' : 'border-slate-50 bg-white text-slate-900'">
            <UsersIcon class="w-10 h-10" :class="newRole === 'ROLE_USER' ? 'text-blue-600' : 'text-slate-200'" /><span class="font-black">일반 사용자</span>
          </button>
          <button @click="newRole = 'ROLE_ADMIN'" class="flex flex-col items-center gap-3 p-8 rounded-3xl border-2 transition-all" :class="newRole === 'ROLE_ADMIN' ? 'border-slate-900 bg-slate-900 text-white' : 'border-slate-50 bg-white text-slate-900'">
            <ShieldCheckIcon class="w-10 h-10" :class="newRole === 'ROLE_ADMIN' ? 'text-white' : 'text-slate-200'" /><span class="font-black">관리자</span>
          </button>
        </div>
        <div class="flex gap-4"><button @click="isRoleModalOpen = false" class="flex-1 py-4 text-slate-400 font-black">취소</button><button @click="confirmRoleChange" class="flex-1 py-4 bg-slate-900 text-white rounded-2xl font-black shadow-xl">저장</button></div>
      </div>
    </Modal>

    <Modal :isOpen="isNicknameModalOpen" @close="isNicknameModalOpen = false">
      <div class="p-10">
        <h3 class="text-3xl font-black text-slate-900 mb-10 tracking-tighter text-center">닉네임 강제 변경</h3>
        <input v-model="newNickname" type="text" class="w-full px-6 py-4 bg-slate-50 border border-slate-100 rounded-2xl mb-10 font-bold text-slate-900 shadow-inner" placeholder="새 닉네임" />
        <div class="flex gap-4"><button @click="isNicknameModalOpen = false" class="flex-1 py-4 text-slate-400 font-black">취소</button><button @click="confirmNicknameChange" class="flex-1 py-4 bg-blue-600 text-white rounded-2xl font-black shadow-xl">변경</button></div>
      </div>
    </Modal>

    <Modal :isOpen="isReportDetailsOpen" @close="isReportDetailsOpen = false" maxWidth="max-w-2xl">
      <div class="p-10">
        <h3 class="text-3xl font-black text-slate-900 mb-10 tracking-tighter">신고 상세 사유</h3>
        <div class="space-y-4 max-h-[400px] overflow-y-auto pr-2 scrollbar-hide">
          <div v-for="detail in reportDetails" :key="detail.id" class="p-6 bg-slate-50 rounded-2xl border border-slate-100 space-y-2">
            <div class="flex justify-between items-center"><span class="px-2 py-1 bg-white text-red-600 rounded text-[10px] font-black border border-red-50">{{ detail.reasonCategory }}</span><span class="text-[10px] font-bold text-slate-400">{{ formatDate(detail.createdAt) }}</span></div>
            <p class="text-sm font-bold text-slate-700">{{ detail.reasonDetails || '상세 사유 없음' }}</p>
          </div>
        </div>
        <button @click="isReportDetailsOpen = false" class="w-full mt-10 py-4 bg-slate-900 text-white rounded-2xl font-black shadow-xl">닫기</button>
      </div>
    </Modal>

    <Modal :isOpen="isNoticeModalOpen" @close="isNoticeModalOpen = false" maxWidth="max-w-3xl">
      <div class="p-10">
        <h3 class="text-3xl font-black text-slate-900 mb-10 tracking-tighter text-center">
          {{ editingNotice ? '공지사항 수정' : '새 공지사항 작성' }}
        </h3>
        <div class="space-y-6">
          <div class="flex gap-4">
            <div class="w-1/3 space-y-2">
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Category</label>
              <div class="relative" ref="noticeCategoryRef">
                <button 
                  @click="isNoticeCategoryOpen = !isNoticeCategoryOpen"
                  class="w-full h-14 px-6 bg-slate-50 border border-transparent rounded-2xl flex items-center justify-between hover:bg-white hover:border-slate-200 transition-all focus:ring-4 focus:ring-blue-500/10 font-bold text-slate-700 shadow-inner"
                >
                  <span>{{ noticeForm.category }}</span>
                  <ChevronDownIcon class="w-5 h-5 text-slate-400 transition-transform duration-300" :class="{'rotate-180': isNoticeCategoryOpen}" />
                </button>

                <transition
                  enter-active-class="transition duration-200 ease-out"
                  enter-from-class="transform scale-95 opacity-0"
                  enter-to-class="transform scale-100 opacity-100"
                  leave-active-class="transition duration-150 ease-in"
                  leave-from-class="transform scale-100 opacity-100"
                  leave-to-class="transform scale-95 opacity-0"
                >
                  <div v-if="isNoticeCategoryOpen" class="absolute left-0 mt-2 w-full bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-[110]">
                    <button
                      v-for="cat in noticeCategories"
                      :key="cat"
                      @click="selectNoticeCategory(cat)"
                      class="w-full px-5 py-3 text-left text-sm font-bold flex items-center justify-between hover:bg-slate-50 transition-colors text-slate-600"
                      :class="{'text-blue-600 bg-blue-50': noticeForm.category === cat}"
                    >
                      {{ cat }}
                      <CheckIcon v-if="noticeForm.category === cat" class="w-4 h-4" />
                    </button>
                  </div>
                </transition>
              </div>
            </div>
            <div class="flex-1 space-y-2">
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Title</label>
              <input v-model="noticeForm.title" type="text" placeholder="제목을 입력하세요" class="w-full px-6 py-4 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white outline-none font-bold text-slate-900 shadow-inner" />
            </div>
          </div>
          
          <div class="space-y-2">
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Content</label>
            <textarea v-model="noticeForm.content" rows="10" placeholder="내용을 입력하세요" class="w-full px-6 py-6 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white outline-none font-medium text-slate-900 resize-none shadow-inner leading-relaxed"></textarea>
          </div>

          <div class="flex items-center gap-3 px-2">
            <input type="checkbox" id="pinned" v-model="noticeForm.isPinned" class="w-5 h-5 rounded border-slate-300 text-slate-900 focus:ring-slate-900" />
            <label for="pinned" class="text-sm font-bold text-slate-600 select-none cursor-pointer">이 공지사항을 상단에 고정합니다</label>
          </div>

          <div class="flex gap-4 pt-4">
            <button @click="isNoticeModalOpen = false" class="flex-1 py-4 text-slate-400 font-black hover:bg-slate-50 rounded-2xl transition-all">취소</button>
            <button @click="saveNotice" class="flex-1 py-4 bg-slate-900 text-white rounded-2xl font-black shadow-xl hover:bg-slate-800 transition-all">
              {{ editingNotice ? '수정 완료' : '작성 완료' }}
            </button>
          </div>
        </div>
      </div>
    </Modal>

    <ConfirmModal :isOpen="confirmState.isOpen" :title="confirmState.title" :message="confirmState.message" :type="confirmState.type" @close="confirmState.isOpen = false" @confirm="handleConfirmAction" />
  </div>
</template>

<style scoped>
.scrollbar-hide::-webkit-scrollbar { display: none; }
.fade-in { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>