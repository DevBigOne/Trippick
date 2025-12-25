<script setup lang="ts">
import { Map, Users, Home, User, LogOut, Bell, ShieldCheck, ChevronDown } from "lucide-vue-next";
import { ref, computed, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { storeToRefs } from "pinia";
import { useNotificationStore } from "@/stores/notification";
import NotificationListModal from "./planner/NotificationListModal.vue";
import ToastContainer from "./ToastContainer.vue";
import { useClickOutside } from "@/composables/useClickOutside";

const emit = defineEmits<{
  (e: "navigate", page: string): void;
  (e: "myPageClick"): void;
}>();

const userStore = useUserStore();
const notificationStore = useNotificationStore();
const { currentUser, isLoggedIn } = storeToRefs(userStore);
const { unreadCount } = storeToRefs(notificationStore);

onMounted(() => {
  if (isLoggedIn.value) {
    notificationStore.initWebSocket();
  }
});

// 로그인 상태 감시하여 연결/해제
watch(isLoggedIn, (newVal) => {
  if (newVal) {
    notificationStore.initWebSocket();
  } else {
    notificationStore.disconnectWebSocket();
  }
});

const route = useRoute();
const router = useRouter();
const currentPage = computed(() => route.name as string);

const handleInvitationUpdate = () => {
  if (route.path === '/planner') {
    router.go(0);
  }
};

const navItems = computed(() => {
  const baseItems = [
    { id: "home", label: "홈", icon: Home },
    { id: "community", label: "커뮤니티", icon: Users },
  ];

  if (isLoggedIn.value) {
    baseItems.splice(1, 0, { id: "planner", label: "여행 플래너", icon: Map });
    
    // 관리자일 경우 관리자 페이지 추가
    if (userStore.isAdmin) {
      baseItems.push({ id: "admin", label: "관리자", icon: ShieldCheck });
    }
  }

  return baseItems;
});

const isDropdownOpen = ref(false);
const isInvitesModalOpen = ref(false);
const dropdownRef = ref<HTMLElement | null>(null);

const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value;
};

useClickOutside(dropdownRef, () => {
  isDropdownOpen.value = false;
});

const openNotifications = () => {
  isInvitesModalOpen.value = true;
  notificationStore.resetUnread();
};

const handleLogout = () => {
  userStore.logout();
  notificationStore.show("로그아웃", "성공적으로 로그아웃되었습니다.", "danger");
  isDropdownOpen.value = false;
  router.push({ name: 'home' });
};
</script>

<template>
  <nav
    class="sticky top-0 z-50 bg-white/90 backdrop-blur-xl border-b border-slate-100 transition-all duration-300"
  >
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex justify-between items-center h-20">
        <!-- Logo -->
        <div
          class="flex items-center gap-2 cursor-pointer group"
          @click="$emit('navigate', 'home')"
        >
          <span
            class="text-3xl font-black tracking-tighter bg-gradient-to-r from-slate-900 via-blue-800 to-slate-900 bg-clip-text text-transparent transition-all group-hover:scale-[1.02]"
          >
            TripPick
          </span>
        </div>

        <!-- Main Menu -->
        <div class="hidden md:flex gap-2 items-center">
          <button
            v-for="item in navItems"
            :key="item.id"
            @click="$emit('navigate', item.id)"
            class="flex items-center gap-2 px-5 py-2.5 rounded-full text-sm font-bold transition-all duration-200"
            :class="
              currentPage === item.id
                ? 'bg-slate-900 text-white shadow-lg shadow-slate-200'
                : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900'
            "
          >
            <component :is="item.icon" class="w-4 h-4" />
            <span>{{ item.label }}</span>
          </button>
        </div>

        <!-- Right Side (User/Auth) -->
        <div class="flex gap-3 items-center">
          <!-- Notification -->
          <button
            v-if="isLoggedIn"
            @click="openNotifications"
            class="p-2.5 rounded-full transition-all relative group"
            :class="unreadCount > 0 ? 'bg-red-50 text-red-500' : 'hover:bg-slate-100 text-slate-400 hover:text-slate-600'"
            title="알림"
          >
            <Bell 
              class="w-5 h-5 transition-transform group-hover:rotate-12" 
              :class="{ 'animate-bounce': unreadCount > 0 }"
            />
            <span 
              v-if="unreadCount > 0" 
              class="absolute top-2 right-2 flex h-2.5 w-2.5"
            >
              <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-red-400 opacity-75"></span>
              <span class="relative inline-flex rounded-full h-2.5 w-2.5 bg-red-500"></span>
            </span>
          </button>

          <!-- Profile / Login -->
          <div v-if="isLoggedIn && currentUser" class="relative inline-block">
            <button
              @click="toggleDropdown"
              class="flex items-center gap-2 pl-2 pr-4 py-1.5 rounded-full border border-slate-200 hover:border-slate-300 hover:shadow-sm transition-all bg-white"
            >
              <div class="w-8 h-8 rounded-full bg-gradient-to-tr from-blue-500 to-purple-600 p-[2px]">
                <div class="w-full h-full rounded-full bg-white flex items-center justify-center overflow-hidden">
                   <img 
                    v-if="currentUser.profileImage" 
                    :src="currentUser.profileImage" 
                    class="w-full h-full object-cover"
                   />
                   <User v-else class="w-4 h-4 text-slate-400" />
                </div>
              </div>
              <span class="text-sm font-bold text-slate-700 hidden sm:inline">{{ currentUser.nickname }}</span>
              <ChevronDown class="w-3 h-3 text-slate-400" />
            </button>

            <div
              v-if="isDropdownOpen"
              ref="dropdownRef"
              class="absolute right-0 w-48 bg-white rounded-2xl shadow-xl py-2 z-[100] border border-slate-100 overflow-hidden ring-1 ring-black/5"
            >
              <div class="px-4 py-3 border-b border-slate-50 mb-1">
                <p class="text-xs text-slate-400 font-medium">Signed in as</p>
                <p class="text-sm font-bold text-slate-900 truncate">{{ currentUser.email }}</p>
              </div>
              <a
                href="#"
                @click.prevent="
                  $emit('myPageClick');
                  isDropdownOpen = false;
                "
                class="flex items-center px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-50 hover:text-blue-600 transition-colors"
              >
                <User class="w-4 h-4 mr-3" />
                마이페이지
              </a>
              <a
                href="#"
                @click.prevent="handleLogout"
                class="flex items-center px-4 py-2.5 text-sm font-medium text-red-500 hover:bg-red-50 transition-colors"
              >
                <LogOut class="w-4 h-4 mr-3" />
                로그아웃
              </a>
            </div>
          </div>

          <button
            v-else
            @click="$emit('myPageClick')"
            class="flex items-center gap-2 px-6 py-2.5 rounded-full bg-slate-900 text-white hover:bg-slate-800 transition-all font-bold text-sm shadow-lg shadow-slate-200"
          >
            <User class="w-4 h-4" />
            <span>로그인</span>
          </button>
        </div>
      </div>
    </div>

    <NotificationListModal
      :isOpen="isInvitesModalOpen"
      @close="isInvitesModalOpen = false"
      @updated="handleInvitationUpdate"
    />
    <ToastContainer />
  </nav>
</template>
