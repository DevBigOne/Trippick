<template>
  <div class="min-h-screen bg-gray-50 py-12 px-4 sm:px-6 lg:px-8 font-sans">
    <div class="max-w-6xl mx-auto">
      <div class="flex justify-between items-center mb-10">
        <h1 class="text-4xl font-extrabold text-gray-900 tracking-tight">관리자 대시보드</h1>
        <div class="flex bg-white rounded-xl p-1.5 shadow-sm border border-gray-200">
          <button @click="currentTab = 'users'" :class="['px-6 py-2.5 rounded-lg text-base font-bold transition-all', currentTab === 'users' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-600 hover:bg-gray-50']">사용자 관리</button>
          <button @click="currentTab = 'notices'" :class="['px-6 py-2.5 rounded-lg text-base font-bold transition-all', currentTab === 'notices' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-600 hover:bg-gray-50']">공지사항 관리</button>
          <button @click="currentTab = 'data'" :class="['px-6 py-2.5 rounded-lg text-base font-bold transition-all', currentTab === 'data' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-600 hover:bg-gray-50']">데이터 관리</button>
        </div>
      </div>

      <!-- 사용자 관리 탭 -->
      <div v-if="currentTab === 'users'" class="space-y-8">
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div v-for="(val, label) in { '전체 사용자': stats.total, '활성 사용자': stats.active, '정지 사용자': stats.suspended, '휴면 사용자': stats.dormant }" :key="label" class="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm transition-transform hover:scale-[1.02]">
            <div class="flex items-center justify-between mb-3">
              <span class="text-sm font-bold text-gray-400 uppercase tracking-widest">{{ label }}</span>
              <UsersIcon v-if="label === '전체 사용자'" class="w-5 h-5 text-blue-500" />
              <div v-else class="w-2.5 h-2.5 rounded-full" :class="{ 'bg-green-500': label === '활성 사용자', 'bg-red-500': label === '정지 사용자', 'bg-gray-400': label === '휴면 사용자' }"></div>
            </div>
            <div class="text-3xl font-black text-gray-900">{{ val }}</div>
          </div>
        </div>

        <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-200 flex flex-wrap gap-4 items-center justify-between">
          <div class="flex flex-wrap items-center gap-4 flex-1">
            <div class="relative min-w-[160px]">
              <ShieldIcon class="absolute left-3.5 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400 pointer-events-none" />
              <select v-model="filterRole" @change="handleFilterChange" class="w-full pl-11 pr-10 py-3 text-base bg-gray-50 border-0 rounded-xl outline-none focus:ring-2 focus:ring-blue-500/20 transition-all appearance-none cursor-pointer font-semibold text-gray-700">
                <option value="">전체 권한</option>
                <option value="ROLE_USER">일반 사용자</option>
                <option value="ROLE_ADMIN">관리자</option>
              </select>
              <ChevronDownIcon class="absolute right-3.5 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400 pointer-events-none" />
            </div>
            <div class="relative flex-1 max-md:max-w-full max-w-md">
              <SearchIcon class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
              <input v-model="searchKeyword" @keyup.enter="handleSearch" type="text" placeholder="아이디 또는 닉네임 검색..." class="w-full pl-12 pr-4 py-3 text-base bg-gray-50 border-0 rounded-xl outline-none focus:ring-2 focus:ring-blue-500/20 transition-all font-medium" />
            </div>
            <button @click="handleSearch" class="px-8 py-3 bg-blue-600 text-white text-base font-black rounded-xl hover:bg-blue-700 transition-all shadow-lg shadow-blue-100">검색</button>
          </div>
          <button @click="loadAll" class="p-3 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-xl transition-all"><RefreshIcon class="w-6 h-6" :class="{'animate-spin': isLoading}" /></button>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden min-h-[700px] flex flex-col">
          <div class="overflow-x-auto flex-1">
            <table class="w-full text-left border-collapse table-fixed">
              <thead>
                <tr class="bg-gray-50/50 text-gray-500 text-xs uppercase tracking-[0.2em] font-black border-b border-gray-100">
                  <th class="px-6 py-5 w-[80px]">ID</th>
                  <th class="px-6 py-5 w-[280px]">사용자 정보</th>
                  <th class="px-6 py-5 min-w-[200px]">이메일 주소</th>
                  <th class="px-6 py-5 w-[130px]">권한</th>
                  <th class="px-6 py-5 w-[130px]">현재 상태</th>
                  <th class="px-6 py-5 w-[280px] text-center">관리</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-50">
                <tr v-for="user in users" :key="user.id" class="hover:bg-blue-50/20 transition-colors h-[85px]">
                  <td class="px-6 py-4 text-base font-mono font-bold text-gray-300">#{{ user.id }}</td>
                  <td class="px-6 py-4">
                    <div class="flex items-center gap-4 truncate">
                      <img :src="user.profileImage || 'https://api.dicebear.com/7.x/avataaars/svg'" class="w-11 h-11 rounded-full border-2 border-white shadow-sm flex-shrink-0" />
                      <div class="flex flex-col truncate">
                        <span class="text-lg font-extrabold text-gray-900 leading-tight truncate">{{ user.nickname }}</span>
                        <span class="text-sm font-bold text-gray-400 truncate">@{{ user.username }}</span>
                      </div>
                    </div>
                  </td>
                  <td class="px-6 py-4 text-base font-semibold text-gray-600 truncate">{{ user.email }}</td>
                  <td class="px-6 py-4">
                    <span class="px-3 py-1 rounded-lg text-[11px] font-black tracking-wider uppercase" :class="user.role === 'ROLE_ADMIN' ? 'bg-purple-100 text-purple-700' : 'bg-blue-100 text-blue-700'">{{ user.role === 'ROLE_ADMIN' ? 'ADMIN' : 'USER' }}</span>
                  </td>
                  <td class="px-6 py-4 text-base">
                    <span class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full text-xs font-black tracking-wide" :class="user.status === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'">
                      <span class="w-2 h-2 rounded-full animate-pulse" :class="user.status === 'ACTIVE' ? 'bg-green-500' : 'bg-red-500'"></span>{{ user.status }}
                    </span>
                  </td>
                  <td class="px-6 py-4">
                    <div class="flex items-center justify-center gap-3 flex-nowrap">
                      <button @click="openRoleModal(user)" class="whitespace-nowrap text-sm font-black px-5 py-2.5 rounded-xl border-2 border-gray-100 hover:border-gray-200 hover:bg-gray-50 text-gray-600 transition-all">권한변경</button>
                      <button @click="handleStatusChange(user.id, user.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE')" class="whitespace-nowrap text-sm font-black px-5 py-2.5 rounded-xl border-2 transition-all shadow-sm" :class="user.status === 'ACTIVE' ? 'text-red-600 border-red-100 hover:bg-red-600 hover:text-white hover:border-red-600' : 'text-green-600 border-green-100 hover:bg-green-600 hover:text-white hover:border-green-600'">{{ user.status === 'ACTIVE' ? '정지' : '해제' }}</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="p-8 bg-gray-50/50 border-t border-gray-100 flex items-center justify-between mt-auto">
            <div class="text-xs font-black text-gray-400 tracking-[0.2em] uppercase">PAGE {{ currentPage }} / {{ totalPages }}</div>
            <div class="flex items-center gap-2">
              <button @click="changePage(1)" :disabled="currentPage === 1" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronsLeftIcon class="w-5 h-5" /></button>
              <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronLeftIcon class="w-5 h-5" /></button>
              <div class="flex items-center gap-1.5 mx-3">
                <button v-for="p in visiblePages" :key="p" @click="changePage(p)" class="w-11 h-11 rounded-xl text-sm font-black transition-all border-2 shadow-sm" :class="p === currentPage ? 'bg-blue-600 text-white border-blue-600 shadow-blue-100' : 'bg-white text-gray-600 hover:bg-gray-50 border-gray-100'">{{ p }}</button>
              </div>
              <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronRightIcon class="w-5 h-5" /></button>
              <button @click="changePage(totalPages)" :disabled="currentPage === totalPages" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronsRightIcon class="w-5 h-5" /></button>
            </div>
          </div>
        </div>
      </div>

      <!-- 공지사항 관리 탭 -->
      <div v-if="currentTab === 'notices'" class="space-y-8">
        <div class="flex justify-between items-center bg-white p-6 rounded-2xl shadow-sm border border-gray-200">
          <div class="flex items-center gap-4">
            <div class="p-3 bg-amber-100 rounded-2xl text-amber-600 shadow-inner"><BellIcon class="w-6 h-6" /></div>
            <h2 class="text-2xl font-black text-gray-900 tracking-tight">공지사항 시스템 관리</h2>
          </div>
          <button @click="openNoticeModal()" class="flex items-center gap-2.5 px-6 py-3 bg-blue-600 text-white text-base font-black rounded-xl hover:bg-blue-700 transition-all shadow-lg shadow-blue-100">
            <PlusIcon class="w-5 h-5" /> 새 소식 발행
          </button>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden min-h-[650px] flex flex-col">
          <div class="overflow-x-auto flex-1">
            <table class="w-full text-left border-collapse table-fixed">
              <thead>
                <tr class="bg-gray-50/50 text-gray-500 text-xs uppercase tracking-[0.2em] font-black border-b border-gray-100">
                  <th class="px-6 py-5 w-[80px]">ID</th>
                  <th class="px-6 py-5 w-[120px]">분류</th>
                  <th class="px-6 py-5">게시글 제목</th>
                  <th class="px-6 py-5 w-[150px]">작성자</th>
                  <th class="px-6 py-5 w-[180px]">등록일자</th>
                  <th class="px-6 py-5 w-[150px] text-center">관리</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-50">
                <tr v-for="notice in notices" :key="notice.id" class="hover:bg-amber-50/20 transition-colors h-[85px]" :class="{'bg-blue-50/10': notice.isPinned}">
                  <td class="px-6 py-4 text-base font-mono font-bold text-gray-300">#{{ notice.id }}</td>
                  <td class="px-6 py-4">
                    <span class="px-3 py-1 rounded-lg text-[11px] font-black tracking-wider uppercase shadow-sm" :class="{ 'bg-red-100 text-red-700': notice.category === '긴급', 'bg-blue-100 text-blue-700': notice.category === '안내', 'bg-green-100 text-green-700': notice.category === '이벤트', 'bg-gray-100 text-gray-700': !['긴급','안내','이벤트'].includes(notice.category) }">{{ notice.category }}</span>
                  </td>
                  <td class="px-6 py-4">
                    <div class="flex items-center gap-3 truncate">
                      <PinIcon v-if="notice.isPinned" class="w-4 h-4 text-blue-600 flex-shrink-0 animate-bounce" />
                      <span class="text-lg font-extrabold text-gray-900 truncate">{{ notice.title }}</span>
                    </div>
                  </td>
                  <td class="px-6 py-4 text-base font-bold text-gray-600">{{ notice.authorNickname }}</td>
                  <td class="px-6 py-4 text-sm font-semibold text-gray-400">{{ formatDate(notice.createdAt) }}</td>
                  <td class="px-6 py-4">
                    <div class="flex items-center justify-center gap-2 flex-nowrap">
                      <button @click="openNoticeModal(notice)" class="p-2.5 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-xl transition-all border-2 border-transparent hover:border-blue-100 flex-shrink-0"><EditIcon class="w-5 h-5" /></button>
                      <button @click="handleDeleteNotice(notice.id)" class="p-2.5 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-xl transition-all border-2 border-transparent hover:border-red-100 flex-shrink-0"><TrashIcon class="w-5 h-5" /></button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="p-8 bg-gray-50/50 border-t border-gray-100 flex items-center justify-between mt-auto">
            <div class="text-xs font-black text-gray-400 tracking-[0.2em] uppercase">PAGE {{ noticePage }} / {{ noticeTotalPages }}</div>
            <div class="flex items-center gap-2">
              <button @click="changeNoticePage(noticePage - 1)" :disabled="noticePage === 1" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronLeftIcon class="w-5 h-5" /></button>
              <button @click="changeNoticePage(noticePage + 1)" :disabled="noticePage === noticeTotalPages" class="p-2.5 border-2 rounded-xl bg-white hover:bg-gray-50 disabled:opacity-30 transition-all"><ChevronRightIcon class="w-5 h-5" /></button>
            </div>
          </div>
        </div>
      </div>

      <!-- 데이터 관리 탭 -->
      <div v-if="currentTab === 'data'" class="grid grid-cols-1 md:grid-cols-2 gap-8">
        <div class="bg-white p-8 rounded-2xl shadow-sm border border-gray-200">
          <div class="flex items-center mb-6">
            <div class="p-3 bg-blue-100 rounded-2xl text-blue-600 shadow-inner"><DatabaseIcon class="w-7 h-7" /></div>
            <h2 class="text-2xl font-black text-gray-900 ml-4 tracking-tight">공공데이터 동기화</h2>
          </div>
          <p class="text-gray-500 mb-8 text-base font-medium leading-relaxed">한국관광공사 TourAPI로부터 최신 관광지 및 행사 정보를 가져와 로컬 데이터베이스를 최신 상태로 유지합니다.</p>
          <div class="mb-8 space-y-3">
            <label class="block text-xs font-black text-gray-400 uppercase tracking-widest">Master Service Key (Decoding)</label>
            <input v-model="serviceKey" type="password" placeholder="API 키를 입력하세요" class="w-full px-5 py-4 bg-gray-50 border-0 rounded-2xl focus:ring-4 focus:ring-blue-500/10 outline-none text-base font-bold transition-all" />
          </div>
          <button @click="handleSync" :disabled="isSyncing || !serviceKey" class="w-full py-4 bg-blue-600 hover:bg-blue-700 text-white text-lg font-black rounded-2xl transition-all shadow-xl shadow-blue-100 disabled:bg-gray-200 disabled:shadow-none">
            {{ isSyncing ? '동기화가 백라운드에서 진행 중...' : '데이터 동기화 시작하기' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 모달들은 기존 유지 -->
    <Modal :isOpen="isRoleModalOpen" @close="closeRoleModal">
      <div class="p-8">
        <div class="flex items-center gap-4 mb-8">
          <div class="p-4 bg-purple-100 rounded-2xl text-purple-600 shadow-inner"><ShieldIcon class="w-8 h-8" /></div>
          <div>
            <h3 class="text-2xl font-black text-gray-900 tracking-tight">권한 등급 변경</h3>
            <p class="text-base font-bold text-gray-400">대상자: {{ selectedUser?.nickname }} <span class="font-normal text-gray-300 ml-1">(@{{ selectedUser?.username }})</span></p>
          </div>
        </div>
        <div class="space-y-5 mb-10">
          <label class="block text-xs font-black text-gray-400 uppercase tracking-[0.2em]">등급 선택</label>
          <div class="grid grid-cols-2 gap-4">
            <button @click="newRole = 'ROLE_USER'" class="flex flex-col items-center gap-3 p-6 rounded-2xl border-2 transition-all text-left" :class="newRole === 'ROLE_USER' ? 'border-blue-500 bg-blue-50/50 shadow-inner' : 'border-gray-100 hover:border-gray-200 bg-white'">
              <UsersIcon class="w-8 h-8" :class="newRole === 'ROLE_USER' ? 'text-blue-600' : 'text-gray-300'" />
              <div class="text-center">
                <div class="text-lg font-black" :class="newRole === 'ROLE_USER' ? 'text-blue-900' : 'text-gray-700'">일반 사용자</div>
                <div class="text-xs font-bold text-gray-400 mt-1">표준 서비스 권한</div>
              </div>
            </button>
            <button @click="newRole = 'ROLE_ADMIN'" class="flex flex-col items-center gap-3 p-6 rounded-2xl border-2 transition-all text-left" :class="newRole === 'ROLE_ADMIN' ? 'border-purple-500 bg-purple-50/50 shadow-inner' : 'border-gray-100 hover:border-gray-200 bg-white'">
              <ShieldCheckIcon class="w-8 h-8" :class="newRole === 'ROLE_ADMIN' ? 'text-purple-600' : 'text-gray-300'" />
              <div class="text-center">
                <div class="text-lg font-black" :class="newRole === 'ROLE_ADMIN' ? 'text-purple-900' : 'text-gray-700'">관리자</div>
                <div class="text-xs font-bold text-gray-400 mt-1">전체 시스템 제어</div>
              </div>
            </button>
          </div>
        </div>
        <div class="flex gap-4">
          <button @click="closeRoleModal" class="flex-1 py-4 text-base font-black text-gray-400 rounded-2xl hover:bg-gray-100 transition-all">변경 취소</button>
          <button @click="confirmRoleChange" class="flex-1 py-4 bg-gray-900 text-white text-base font-black rounded-2xl hover:bg-gray-800 transition-all shadow-xl shadow-gray-200">설정 저장</button>
        </div>
      </div>
    </Modal>

    <!-- 공지사항 작성/수정 모달 (너비 확장) -->
    <Modal :isOpen="isNoticeModalOpen" @close="closeNoticeModal" maxWidth="max-w-4xl">
      <div class="p-2"> <!-- 내부 여백 미세 조정 -->
        <h3 class="text-2xl font-black text-gray-900 mb-8 tracking-tight">{{ editingNotice ? '공지사항 수정하기' : '새로운 소식 발행하기' }}</h3>
        <form @submit.prevent="saveNotice" class="space-y-6">
          <div class="grid grid-cols-2 gap-6">
            <div class="space-y-2">
              <label class="text-xs font-black text-gray-400 uppercase tracking-widest">분류 태그</label>
              <select v-model="noticeForm.category" class="w-full px-4 py-3.5 bg-gray-50 border-0 rounded-2xl outline-none focus:ring-4 focus:ring-blue-500/10 text-base font-bold text-gray-700">
                <option value="안내">안내</option>
                <option value="점검">점검</option>
                <option value="이벤트">이벤트</option>
                <option value="긴급">긴급</option>
              </select>
            </div>
            <div class="flex items-center gap-3 pt-7">
              <input type="checkbox" id="isPinned" v-model="noticeForm.isPinned" class="w-5 h-5 text-blue-600 border-gray-200 rounded-lg focus:ring-blue-500" />
              <label for="isPinned" class="text-base font-extrabold text-gray-700 cursor-pointer select-none">상단에 고정하기</label>
            </div>
          </div>
          <div class="space-y-2">
            <label class="text-xs font-black text-gray-400 uppercase tracking-widest">공지 제목</label>
            <input v-model="noticeForm.title" type="text" placeholder="핵심 내용을 입력하세요" class="w-full px-5 py-4 bg-gray-50 border-0 rounded-2xl focus:ring-4 focus:ring-blue-500/10 outline-none text-lg font-black text-gray-900 placeholder:text-gray-300" required />
          </div>
          <div class="space-y-2">
            <label class="text-xs font-black text-gray-400 uppercase tracking-widest">본문 내용</label>
            <textarea v-model="noticeForm.content" rows="12" placeholder="상세 내용을 자유롭게 입력하세요..." class="w-full px-5 py-4 bg-gray-50 border-0 rounded-2xl focus:ring-4 focus:ring-blue-500/10 outline-none text-base font-medium text-gray-700 resize-none placeholder:text-gray-300" required></textarea>
          </div>
          <div class="flex gap-4 pt-6">
            <button type="button" @click="closeNoticeModal" class="flex-1 py-4 text-base font-black text-gray-400 rounded-2xl hover:bg-gray-100 transition-all">취소</button>
            <button type="submit" class="flex-1 py-4 bg-blue-600 text-white text-lg font-black rounded-2xl hover:bg-blue-700 transition-all shadow-xl shadow-blue-100">발행하기</button>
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

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { 
  Users as UsersIcon, Database as DatabaseIcon, Search as SearchIcon, 
  RefreshCcw as RefreshIcon, ChevronLeft as ChevronLeftIcon, ChevronRight as ChevronRightIcon,
  ChevronsLeft as ChevronsLeftIcon, ChevronsRight as ChevronsRightIcon,
  Shield as ShieldIcon, ShieldCheck as ShieldCheckIcon, ChevronDown as ChevronDownIcon,
  Bell as BellIcon, Plus as PlusIcon, Pin as PinIcon, Edit as EditIcon, Trash as TrashIcon
} from 'lucide-vue-next';
import Modal from '@/components/Modal.vue';
import ConfirmModal from '@/components/ConfirmModal.vue';
import { useNotificationStore } from '@/stores/notification';
import { syncTourApi, fetchAllUsers, fetchUserStats, updateUserStatus, updateUserRole, createNotice, updateNotice, deleteNotice } from '@/api/admin';
import axios from 'axios';

const currentTab = ref('users');
const isSyncing = ref(false);
const isLoading = ref(false);
const serviceKey = ref('');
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
  let start = Math.max(currentPage.value - Math.floor(range / 2), 1);
  let end = start + range - 1;
  if (end > totalPages.value) { end = totalPages.value; start = Math.max(end - range + 1, 1); }
  const pages = [];
  for (let i = start; i <= end; i++) { if (i >= 1 && i <= totalPages.value) pages.push(i); }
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