<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { 
  Users as UsersIcon, Database as DatabaseIcon, Search as SearchIcon, 
  RefreshCcw as RefreshIcon, ChevronLeft as ChevronLeftIcon, ChevronRight as ChevronRightIcon,
  ChevronsLeft as ChevronsLeftIcon, ChevronsRight as ChevronsRightIcon,
  Shield as ShieldIcon, ShieldCheck as ShieldCheckIcon, ChevronDown as ChevronDownIcon,
  Bell as BellIcon, Plus as PlusIcon, Pin as PinIcon, Edit as EditIcon, Trash as TrashIcon,
  Check as CheckIcon
} from 'lucide-vue-next';
import Modal from '@/components/Modal.vue';
import ConfirmModal from '@/components/ConfirmModal.vue';
import { useNotificationStore } from '@/stores/notification';
import { syncTourApi, fetchAllUsers, fetchUserStats, updateUserStatus, updateUserRole, createNotice, updateNotice, deleteNotice } from '@/api/admin';
import axios from 'axios';
import { useClickOutside } from '@/composables/useClickOutside';

const currentTab = ref('users');
const isSyncing = ref(false);
const isLoading = ref(false);
const serviceKey = ref('');
const notificationStore = useNotificationStore();

// 권한 필터 드롭다운 상태
const isFilterOpen = ref(false);
const filterRef = ref<HTMLElement | null>(null);
useClickOutside(filterRef, () => {
  isFilterOpen.value = false;
});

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
const selectedUser = ref<any>(null);
const newRole = ref('');
const users = ref<any[]>([]);
const stats = ref({ total: 0, active: 0, suspended: 0, dormant: 0 });
const currentPage = ref(1);
const totalPages = ref(1);
const limit = 10;
const filterRole = ref('');
const searchKeyword = ref('');

const visiblePages = computed(() => {
  const range = 5;
  const total = totalPages.value;
  
  // 현재 페이지가 속한 블록 계산 (1-based 기준)
  const currentBlock = Math.ceil(currentPage.value / range);
  
  const start = (currentBlock - 1) * range + 1;
  const end = Math.min(start + range - 1, total);
  
  const pages = [];
  for (let i = start; i <= end; i++) {
    if (i >= 1 && i <= total) pages.push(i);
  }
  return pages;
});

const notices = ref<any[]>([]);
const isNoticeModalOpen = ref(false);
const editingNotice = ref<any>(null);
const noticePage = ref(1);
const noticeTotalPages = ref(1);
const noticeForm = ref({ title: '', content: '', category: '안내', isPinned: false });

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
    users.value = data.users;
    totalPages.value = data.totalPages;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};
const loadNotices = async () => {
  isLoading.value = true;
  try {
    const response = await axios.get(`/api/notices?page=${noticePage.value}&limit=8`);
    notices.value = response.data.notices;
    noticeTotalPages.value = response.data.totalPages;
  } catch (error) { console.error(error); } finally { isLoading.value = false; }
};

const loadAll = () => { loadStats(); loadUsers(); loadNotices(); };
const handleSearch = () => { currentPage.value = 1; loadUsers(); };
const handleFilterChange = () => { currentPage.value = 1; loadUsers(); };
const changePage = (page: number) => { if (page < 1 || page > totalPages.value) return; currentPage.value = page; loadUsers(); };
const changeNoticePage = (page: number) => { if (page < 1 || page > noticeTotalPages.value) return; noticePage.value = page; loadNotices(); };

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

const handleStatusChange = (userId: number, status: string) => {
  const action = status === 'ACTIVE' ? '해제' : '정지';
  openConfirm(
    '사용자 상태 변경',
    `정말 해당 사용자를 ${action} 처리하시겠습니까?`,
    status === 'ACTIVE' ? 'info' : 'danger',
    async () => {
      try { await updateUserStatus(userId, status); notificationStore.show('성공', `상태 변경 완료`, 'success'); loadAll(); } catch (error) { notificationStore.show('실패', '오류 발생', 'error'); }
    }
  );
};

const openRoleModal = (user: any) => { selectedUser.value = user; newRole.value = user.role; isRoleModalOpen.value = true; };
const closeRoleModal = () => { isRoleModalOpen.value = false; selectedUser.value = null; };
const confirmRoleChange = async () => {
  if (!selectedUser.value) return;
  try {
    await updateUserRole(selectedUser.value.id, newRole.value);
    notificationStore.show('성공', '권한 변경 완료', 'success');
    closeRoleModal(); loadAll();
  } catch (error) { notificationStore.show('실패', '오류 발생', 'error'); }
};

const openNoticeModal = (notice: any = null) => {
  if (notice) {
    editingNotice.value = notice;
    noticeForm.value = { title: notice.title, content: notice.content, category: notice.category, isPinned: notice.isPinned };
  } else {
    editingNotice.value = null;
    noticeForm.value = { title: '', content: '', category: '안내', isPinned: false };
  }
  isNoticeModalOpen.value = true;
};
const closeNoticeModal = () => { isNoticeModalOpen.value = false; editingNotice.value = null; };
const saveNotice = async () => {
  try {
    if (editingNotice.value) { await updateNotice(editingNotice.value.id, noticeForm.value); notificationStore.show('성공', '수정 완료', 'success'); }
    else { await createNotice(noticeForm.value); notificationStore.show('성공', '등록 완료', 'success'); }
    closeNoticeModal(); loadNotices();
  } catch (error) { notificationStore.show('실패', '저장 오류', 'error'); }
};
const handleDeleteNotice = (id: number) => {
  openConfirm('공지사항 삭제', '정말 이 공지사항을 삭제하시겠습니까?', 'danger', async () => {
    try { await deleteNotice(id); notificationStore.show('성공', '삭제 완료', 'success'); loadNotices(); } catch (error) { notificationStore.show('실패', '삭제 오류', 'error'); }
  });
};

const handleSync = () => {
  if (!serviceKey.value) return;
  openConfirm('데이터 동기화', 'TourAPI 동기화를 시작하시겠습니까?\n이 작업은 시간이 소요될 수 있습니다.', 'warning', async () => {
    isSyncing.value = true;
    try {
      const result = await syncTourApi(serviceKey.value);
      notificationStore.show('동기화 시작', result.message, 'success');
      serviceKey.value = '';
    } catch (error) { notificationStore.show('실패', '오류 발생', 'error'); } finally { isSyncing.value = false; }
  });
};

onMounted(() => { loadAll(); });
</script>

<template>
  <div class="min-h-screen bg-slate-50 pb-24 pt-12 px-4 sm:px-6 lg:px-8 font-sans">
    <div class="max-w-[1600px] mx-auto">
      <div class="flex flex-col lg:flex-row justify-between items-start lg:items-end mb-12 gap-6">
        <div>
          <span class="inline-block py-1 px-3 rounded-full bg-slate-900 text-white text-[10px] font-bold tracking-[0.2em] uppercase mb-4 shadow-md">Admin Console</span>
          <h1 class="text-4xl md:text-5xl font-black text-slate-900 tracking-tighter">관리자 대시보드</h1>
        </div>
        <div class="flex bg-white rounded-2xl p-1.5 shadow-sm border border-slate-100 ring-1 ring-black/5">
          <button @click="currentTab = 'users'" :class="['px-8 py-3 rounded-xl text-sm font-black transition-all', currentTab === 'users' ? 'bg-slate-900 text-white shadow-lg' : 'text-slate-500 hover:bg-slate-50']">사용자 관리</button>
          <button @click="currentTab = 'notices'" :class="['px-8 py-3 rounded-xl text-sm font-black transition-all', currentTab === 'notices' ? 'bg-slate-900 text-white shadow-lg' : 'text-slate-500 hover:bg-slate-50']">공지사항 관리</button>
          <button @click="currentTab = 'data'" :class="['px-8 py-3 rounded-xl text-sm font-black transition-all', currentTab === 'data' ? 'bg-slate-900 text-white shadow-lg' : 'text-slate-500 hover:bg-slate-50']">데이터 관리</button>
        </div>
      </div>

      <!-- 사용자 관리 탭 -->
      <div v-if="currentTab === 'users'" class="space-y-10">
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div v-for="(val, label) in { '전체 사용자': stats.total, '활성 사용자': stats.active, '정지 사용자': stats.suspended, '휴면 사용자': stats.dormant }" :key="label" class="bg-white p-10 rounded-[2.5rem] border border-slate-100 shadow-sm transition-all hover:shadow-2xl hover:-translate-y-1 group cursor-default relative overflow-hidden">
            <div class="flex items-center justify-between mb-6">
              <span class="text-[11px] font-black text-slate-400 uppercase tracking-[0.2em]">{{ label }}</span>
              <div class="w-3 h-3 rounded-full shadow-sm" :class="{ 'bg-blue-500 shadow-blue-200': label === '전체 사용자', 'bg-green-500 shadow-green-200': label === '활성 사용자', 'bg-red-500 shadow-red-200': label === '정지 사용자', 'bg-slate-300 shadow-slate-100': label === '휴면 사용자' }"></div>
            </div>
            <div class="text-5xl md:text-6xl font-black text-slate-900 tracking-tighter transition-colors group-hover:text-blue-600">{{ val.toLocaleString() }}</div>
          </div>
        </div>

        <div class="bg-white p-8 rounded-[2rem] shadow-sm border border-slate-100 flex flex-col lg:flex-row gap-6 items-center">
          <!-- 커스텀 권한 필터 드롭다운 -->
          <div class="relative w-full lg:w-56" ref="filterRef">
            <button 
              @click="isFilterOpen = !isFilterOpen"
              class="w-full h-16 px-6 bg-slate-50 border border-transparent rounded-2xl flex items-center justify-between hover:bg-slate-100 transition-all focus:ring-4 focus:ring-blue-500/10 shadow-inner"
            >
              <span class="text-base font-bold text-slate-700">{{ currentFilterLabel }}</span>
              <ChevronDownIcon class="w-5 h-5 text-slate-400 transition-transform duration-300" :class="{'rotate-180': isFilterOpen}" />
            </button>

            <!-- 드롭다운 메뉴 -->
            <transition
              enter-active-class="transition duration-200 ease-out"
              enter-from-class="transform scale-95 opacity-0"
              enter-to-class="transform scale-100 opacity-100"
              leave-active-class="transition duration-150 ease-in"
              leave-from-class="transform scale-100 opacity-100"
              leave-to-class="transform scale-95 opacity-0"
            >
              <div v-if="isFilterOpen" class="absolute left-0 mt-1 w-full bg-white rounded-2xl shadow-2xl border border-slate-100 py-2 z-50 ring-1 ring-black/5">
                <button
                  v-for="opt in roleOptions"
                  :key="opt.value"
                  @click="selectFilter(opt.value)"
                  class="w-full px-5 py-4 text-left text-sm font-bold flex items-center justify-between transition-colors"
                  :class="filterRole === opt.value ? 'text-blue-600 bg-blue-50' : 'text-slate-600 hover:bg-slate-50'"
                >
                  {{ opt.label }}
                  <CheckIcon v-if="filterRole === opt.value" class="w-4 h-4" />
                </button>
              </div>
            </transition>
          </div>

          <!-- 검색창 -->
          <div class="relative flex-1 w-full group">
            <SearchIcon class="absolute left-6 top-1/2 -translate-y-1/2 w-6 h-6 text-slate-400 group-focus-within:text-blue-500 transition-colors" />
            <input v-model="searchKeyword" @keyup.enter="handleSearch" type="text" placeholder="아이디 또는 닉네임으로 검색..." class="w-full pl-16 pr-32 h-16 text-lg bg-slate-50 border-transparent rounded-2xl outline-none focus:ring-4 focus:ring-blue-500/10 focus:bg-white transition-all font-bold text-slate-900 shadow-inner" />
            <button @click="handleSearch" class="absolute right-3 top-1/2 -translate-y-1/2 px-8 h-11 bg-slate-900 text-white text-sm font-black rounded-xl hover:bg-slate-800 transition-all shadow-lg active:scale-95">조회하기</button>
          </div>

          <!-- 새로고침 -->
          <button @click="loadAll" class="h-16 w-16 flex items-center justify-center text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-2xl transition-all border border-transparent hover:border-blue-100 bg-slate-50 shadow-inner group">
            <RefreshIcon class="w-7 h-7 transition-all" :class="{'animate-spin text-blue-600': isLoading}" />
          </button>
        </div>

        <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden min-h-[700px] flex flex-col">
          <div class="overflow-x-auto flex-1">
            <table class="w-full text-left border-collapse table-fixed">
              <thead>
                <tr class="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-[0.2em] font-black border-b border-slate-100">
                  <th class="px-8 py-6 w-[100px]">ID</th>
                  <th class="px-8 py-6 w-[320px]">User Info</th>
                  <th class="px-8 py-6 min-w-[240px]">Email Address</th>
                  <th class="px-8 py-6 w-[150px]">Role</th>
                  <th class="px-8 py-6 w-[150px]">Status</th>
                  <th class="px-8 py-6 w-[280px] text-center">Actions</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-slate-50">
                <tr v-for="user in users" :key="user.id" class="hover:bg-slate-50/50 transition-colors h-[90px]">
                  <td class="px-8 py-4 text-base font-mono font-bold text-slate-300">#{{ user.id }}</td>
                  <td class="px-8 py-4">
                    <div class="flex items-center gap-4 truncate">
                      <img :src="user.profileImage || 'https://api.dicebear.com/7.x/avataaars/svg'" class="w-12 h-12 rounded-xl border-2 border-white shadow-sm flex-shrink-0 object-cover" />
                      <div class="flex flex-col truncate">
                        <span class="text-lg font-black text-slate-900 leading-tight truncate">{{ user.nickname }}</span>
                        <span class="text-sm font-bold text-slate-400 truncate">@{{ user.username }}</span>
                      </div>
                    </div>
                  </td>
                  <td class="px-8 py-4 text-base font-bold text-slate-600 truncate">{{ user.email }}</td>
                  <td class="px-8 py-4">
                    <span class="px-3 py-1 rounded-lg text-[10px] font-black tracking-wider uppercase shadow-sm" :class="user.role === 'ROLE_ADMIN' ? 'bg-slate-900 text-white' : 'bg-blue-50 text-blue-600 border border-blue-100'">{{ user.role === 'ROLE_ADMIN' ? 'ADMIN' : 'USER' }}</span>
                  </td>
                  <td class="px-8 py-4 text-base">
                    <span class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full text-[10px] font-black tracking-wide border shadow-sm" :class="user.status === 'ACTIVE' ? 'bg-green-50 text-green-600 border-green-100' : 'bg-red-50 text-red-600 border-red-100'">
                      <span class="w-1.5 h-1.5 rounded-full animate-pulse" :class="user.status === 'ACTIVE' ? 'bg-green-500' : 'bg-red-500'"></span>{{ user.status }}
                    </span>
                  </td>
                  <td class="px-8 py-4">
                    <div class="flex items-center justify-center gap-3 flex-nowrap">
                      <button @click="openRoleModal(user)" class="whitespace-nowrap text-xs font-black px-5 py-2.5 rounded-xl border border-slate-200 hover:border-slate-900 hover:bg-slate-900 hover:text-white transition-all shadow-sm">권한변경</button>
                      <button @click="handleStatusChange(user.id, user.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE')" class="whitespace-nowrap text-xs font-black px-5 py-2.5 rounded-xl border transition-all shadow-sm" :class="user.status === 'ACTIVE' ? 'text-red-600 border-red-100 hover:bg-red-600 hover:text-white hover:border-red-600' : 'text-green-600 border-green-100 hover:bg-green-600 hover:text-white hover:border-green-600'">{{ user.status === 'ACTIVE' ? '정지' : '해제' }}</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="p-10 bg-slate-50/30 border-t border-slate-100 flex items-center justify-between mt-auto">
            <div class="text-[10px] font-black text-slate-400 tracking-[0.2em] uppercase">PAGE {{ currentPage }} / {{ totalPages }}</div>
            <div class="flex items-center gap-2">
              <button @click="changePage(1)" :disabled="currentPage === 1" class="p-3 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed" title="처음 페이지"><ChevronsLeftIcon class="w-5 h-5" /></button>
              <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="p-3 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed" title="이전 페이지"><ChevronLeftIcon class="w-5 h-5" /></button>
              <div class="flex items-center gap-2 mx-4">
                <button v-for="p in visiblePages" :key="p" @click="changePage(p)" class="w-11 h-11 rounded-xl text-sm font-black transition-all border shadow-sm" :class="p === currentPage ? 'bg-slate-900 text-white border-slate-900 shadow-slate-200' : 'bg-white text-slate-500 hover:bg-slate-50 border-slate-100'">{{ p }}</button>
              </div>
              <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="p-3 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed" title="다음 페이지"><ChevronRightIcon class="w-5 h-5" /></button>
              <button @click="changePage(totalPages)" :disabled="currentPage === totalPages" class="p-3 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 disabled:opacity-20 transition-all shadow-sm disabled:cursor-not-allowed" title="마지막 페이지"><ChevronsRightIcon class="w-5 h-5" /></button>
            </div>
          </div>
        </div>
      </div>

      <!-- 공지사항 관리 탭 -->
      <div v-if="currentTab === 'notices'" class="space-y-10">
        <div class="flex justify-between items-center bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100">
          <div class="flex items-center gap-5">
            <div class="p-4 bg-slate-900 rounded-2xl text-white shadow-xl"><BellIcon class="w-8 h-8" /></div>
            <div>
              <span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">Notice Management</span>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">공지사항 시스템 관리</h2>
            </div>
          </div>
          <button @click="openNoticeModal()" class="flex items-center gap-2.5 px-8 py-4 bg-slate-900 text-white text-base font-black rounded-2xl hover:bg-slate-800 transition-all shadow-xl shadow-slate-200 active:scale-95">
            <PlusIcon class="w-5 h-5 text-blue-400" /> 공지글 작성
          </button>
        </div>

        <div class="bg-white rounded-[2.5rem] shadow-sm border border-slate-100 overflow-hidden min-h-[650px] flex flex-col">
          <div class="overflow-x-auto flex-1">
            <table class="w-full text-left border-collapse table-fixed">
              <thead>
                <tr class="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-[0.2em] font-black border-b border-slate-100">
                  <th class="px-8 py-6 w-[100px]">ID</th>
                  <th class="px-8 py-6 w-[150px]">Category</th>
                  <th class="px-8 py-6">Title</th>
                  <th class="px-8 py-6 w-[180px]">Author</th>
                  <th class="px-8 py-6 w-[200px]">Date</th>
                  <th class="px-8 py-6 w-[180px] text-center">Actions</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-slate-50">
                <tr v-for="notice in notices" :key="notice.id" class="hover:bg-slate-50/50 transition-colors h-[90px]" :class="{'bg-blue-50/10': notice.isPinned}">
                  <td class="px-8 py-4 text-base font-mono font-bold text-slate-300">#{{ notice.id }}</td>
                  <td class="px-8 py-4">
                    <span class="px-3 py-1 rounded-lg text-[10px] font-black tracking-wider uppercase shadow-sm" :class="{ 'bg-red-100 text-red-700': notice.category === '긴급', 'bg-blue-100 text-blue-700': notice.category === '안내', 'bg-green-100 text-green-700': notice.category === '이벤트', 'bg-slate-100 text-slate-700': !['긴급','안내','이벤트'].includes(notice.category) }">{{ notice.category }}</span>
                  </td>
                  <td class="px-8 py-4">
                    <div class="flex items-center gap-3 truncate">
                      <PinIcon v-if="notice.isPinned" class="w-4 h-4 text-blue-600 flex-shrink-0 animate-bounce" />
                      <span class="text-lg font-black text-slate-900 truncate">{{ notice.title }}</span>
                    </div>
                  </td>
                  <td class="px-8 py-4 text-base font-bold text-slate-600">{{ notice.authorNickname }}</td>
                  <td class="px-8 py-4 text-sm font-bold text-slate-400">{{ formatDate(notice.createdAt) }}</td>
                  <td class="px-8 py-4">
                    <div class="flex items-center justify-center gap-3 flex-nowrap">
                      <button @click="openNoticeModal(notice)" class="p-3 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-xl transition-all border border-transparent hover:border-blue-100"><EditIcon class="w-5 h-5" /></button>
                      <button @click="handleDeleteNotice(notice.id)" class="p-3 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-xl transition-all border border-transparent hover:border-red-100"><TrashIcon class="w-5 h-5" /></button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="p-10 bg-slate-50/30 border-t border-slate-100 flex items-center justify-between mt-auto">
            <div class="text-[10px] font-black text-slate-400 tracking-[0.2em] uppercase">PAGE {{ noticePage }} / {{ noticeTotalPages }}</div>
            <div class="flex items-center gap-2">
              <button @click="changeNoticePage(noticePage - 1)" :disabled="noticePage === 1" class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 disabled:opacity-30 hover:bg-gray-50 transition-all"><ChevronLeftIcon class="w-5 h-5" /></button>
              <button @click="changeNoticePage(noticePage + 1)" :disabled="noticePage === noticeTotalPages" class="p-3 rounded-xl bg-white border border-slate-200 text-slate-400 disabled:opacity-30 hover:bg-gray-50 transition-all"><ChevronRightIcon class="w-5 h-5" /></button>
            </div>
          </div>
        </div>
      </div>

      <!-- 데이터 관리 탭 -->
      <div v-if="currentTab === 'data'" class="grid grid-cols-1 md:grid-cols-2 gap-10">
        <div class="bg-white p-10 rounded-[2.5rem] shadow-sm border border-slate-100 relative overflow-hidden group">
          <div class="flex items-center mb-8">
            <div class="p-4 bg-slate-900 rounded-2xl text-white shadow-xl"><DatabaseIcon class="w-8 h-8" /></div>
            <div class="ml-5">
              <span class="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-1 block">Data Synchronization</span>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">공공데이터 동기화</h2>
            </div>
          </div>
          <p class="text-slate-500 mb-10 text-base font-medium leading-relaxed">한국관광공사 TourAPI로부터 최신 관광지 및 행사 정보를 가져와 로컬 데이터베이스를 최신 상태로 유지합니다.</p>
          <div class="mb-10 space-y-3">
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Master Service Key</label>
            <input v-model="serviceKey" type="password" placeholder="API 키를 입력하세요" class="w-full px-6 py-5 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 focus:bg-white outline-none text-base font-bold transition-all shadow-inner" />
          </div>
          <button @click="handleSync" :disabled="isSyncing || !serviceKey" class="w-full py-5 bg-slate-900 hover:bg-slate-800 text-white text-lg font-black rounded-2xl transition-all shadow-2xl shadow-slate-200 disabled:bg-slate-100 disabled:text-slate-300 disabled:shadow-none">
            {{ isSyncing ? '동기화가 진행 중입니다...' : '데이터 동기화 시작하기' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 모달들은 기존 유지 -->
    <Modal :isOpen="isRoleModalOpen" @close="closeRoleModal">
      <div class="p-10">
        <div class="flex items-center gap-5 mb-10">
          <div class="p-5 bg-slate-900 rounded-2xl text-white shadow-xl"><ShieldIcon class="w-8 h-8" /></div>
          <div>
            <h3 class="text-3xl font-black text-slate-900 tracking-tighter">권한 등급 변경</h3>
            <p class="text-base font-bold text-slate-400">대상자: {{ selectedUser?.nickname }} <span class="font-normal text-slate-300 ml-1">(@{{ selectedUser?.username }})</span></p>
          </div>
        </div>
        <div class="space-y-6 mb-12">
          <label class="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] ml-1">등급 선택</label>
          <div class="grid grid-cols-2 gap-4 md:gap-6">
            <button @click="newRole = 'ROLE_USER'" class="flex flex-col items-center gap-3 p-6 md:p-8 rounded-3xl border-2 transition-all text-left" :class="newRole === 'ROLE_USER' ? 'border-blue-500 bg-blue-50 shadow-inner' : 'border-slate-50 hover:border-slate-100 bg-white'">
              <UsersIcon class="w-8 h-8 md:w-10 md:h-10" :class="newRole === 'ROLE_USER' ? 'text-blue-600' : 'text-slate-200'" />
              <div class="text-center">
                <div class="text-base md:text-lg font-black whitespace-nowrap" :class="newRole === 'ROLE_USER' ? 'text-blue-900' : 'text-slate-700'">일반 사용자</div>
                <div class="text-[10px] font-bold text-slate-400 mt-1 uppercase tracking-tighter">Standard</div>
              </div>
            </button>
            <button @click="newRole = 'ROLE_ADMIN'" class="flex flex-col items-center gap-3 p-6 md:p-8 rounded-3xl border-2 transition-all text-left" :class="newRole === 'ROLE_ADMIN' ? 'border-slate-900 bg-slate-900 shadow-xl' : 'border-slate-50 hover:border-slate-100 bg-white'">
              <ShieldCheckIcon class="w-8 h-8 md:w-10 md:h-10" :class="newRole === 'ROLE_ADMIN' ? 'text-white' : 'text-slate-200'" />
              <div class="text-center">
                <div class="text-base md:text-lg font-black whitespace-nowrap" :class="newRole === 'ROLE_ADMIN' ? 'text-white' : 'text-slate-700'">관리자</div>
                <div class="text-[10px] font-bold mt-1 uppercase tracking-tighter" :class="newRole === 'ROLE_ADMIN' ? 'text-slate-400' : 'text-slate-400'">Full Control</div>
              </div>
            </button>
          </div>
        </div>
        <div class="flex gap-4">
          <button @click="closeRoleModal" class="flex-1 py-4 text-base font-black text-slate-400 rounded-2xl hover:bg-slate-50 transition-all">취소</button>
          <button @click="confirmRoleChange" class="flex-1 py-4 bg-slate-900 text-white text-base font-black rounded-2xl hover:bg-slate-800 transition-all shadow-2xl shadow-slate-200">설정 저장</button>
        </div>
      </div>
    </Modal>

    <!-- 공지사항 작성/수정 모달 -->
    <Modal :isOpen="isNoticeModalOpen" @close="closeNoticeModal" maxWidth="max-w-4xl">
      <div class="p-4">
        <h3 class="text-3xl font-black text-slate-900 mb-10 tracking-tighter">{{ editingNotice ? '공지사항 수정' : '새로운 소식 발행' }}</h3>
        <form @submit.prevent="saveNotice" class="space-y-8">
          <div class="grid grid-cols-2 gap-8">
            <div class="space-y-3">
              <label class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Category</label>
              <select v-model="noticeForm.category" class="w-full px-5 py-4 bg-slate-50 border-transparent rounded-2xl outline-none focus:ring-4 focus:ring-blue-500/10 text-base font-bold text-slate-700">
                <option value="안내">안내</option>
                <option value="점검">점검</option>
                <option value="이벤트">이벤트</option>
                <option value="긴급">긴급</option>
              </select>
            </div>
            <div class="flex items-center gap-4 pt-8">
              <input type="checkbox" id="isPinned" v-model="noticeForm.isPinned" class="w-6 h-6 text-blue-600 border-slate-200 rounded-xl focus:ring-blue-500" />
              <label for="isPinned" class="text-base font-black text-slate-700 cursor-pointer select-none">상단 고정하기</label>
            </div>
          </div>
          <div class="space-y-3">
            <label class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Title</label>
            <input v-model="noticeForm.title" type="text" placeholder="핵심 내용을 입력하세요" class="w-full px-6 py-5 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 outline-none text-xl font-black text-slate-900 placeholder:text-slate-200 shadow-inner" required />
          </div>
          <div class="space-y-3">
            <label class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1">Content</label>
            <textarea v-model="noticeForm.content" rows="12" placeholder="상세 내용을 입력하세요..." class="w-full px-6 py-5 bg-slate-50 border-transparent rounded-2xl focus:ring-4 focus:ring-blue-500/10 outline-none text-lg font-medium text-slate-700 resize-none placeholder:text-slate-200 shadow-inner" required></textarea>
          </div>
          <div class="flex gap-4 pt-6">
            <button type="button" @click="closeNoticeModal" class="flex-1 py-5 text-base font-black text-slate-400 rounded-2xl hover:bg-slate-50 transition-all">취소</button>
            <button type="submit" class="flex-1 py-5 bg-blue-600 text-white text-lg font-black rounded-2xl hover:bg-blue-700 transition-all shadow-2xl shadow-blue-100">발행하기</button>
          </div>
        </form>
      </div>
    </Modal>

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
