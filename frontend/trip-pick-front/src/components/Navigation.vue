<script setup lang="ts">
import { Map, Users, Home, User, LogOut, Bell, ShieldCheck } from "lucide-vue-next";
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { storeToRefs } from "pinia";
import { useNotificationStore } from "@/stores/notification";
import NotificationListModal from "./planner/NotificationListModal.vue";
import { useClickOutside } from "@/composables/useClickOutside";

const emit = defineEmits<{
  (e: "navigate", page: string): void;
  (e: "myPageClick"): void;
}>();

const userStore = useUserStore();
const notificationStore = useNotificationStore();
const { currentUser, isLoggedIn } = storeToRefs(userStore);
const { unreadCount } = storeToRefs(notificationStore);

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
    class="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-gray-200 shadow-sm relative"
  >
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex justify-between items-center h-16">
        <div
          class="flex items-center gap-2 cursor-pointer"
          @click="$emit('navigate', 'home')"
        >
          <div
            class="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center shadow-md"
          >
            <Map class="w-6 h-6 text-white" />
          </div>
          <span
            class="text-xl bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent font-bold"
          >
            TripPick
          </span>
        </div>

        <div class="flex gap-1 items-center">
          <button
            v-for="item in navItems"
            :key="item.id"
            @click="$emit('navigate', item.id)"
            class="flex items-center gap-2 px-4 py-2 rounded-lg transition-all"
            :class="
              currentPage === item.id
                ? 'bg-gradient-to-r from-blue-500 to-purple-600 text-white shadow-md'
                : 'text-gray-600 hover:bg-gray-100'
            "
          >
            <component :is="item.icon" class="w-4 h-4" />
            <span class="hidden sm:inline">{{ item.label }}</span>
          </button>

          <div v-if="isLoggedIn && currentUser" class="relative inline-block">
            <button
              @click="toggleDropdown"
              class="flex items-center gap-2 px-4 py-2 rounded-lg transition-all border"
              :class="
                currentPage === 'mypage'
                  ? 'bg-gradient-to-r from-blue-500 to-purple-600 text-white shadow-md border-transparent'
                  : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
              "
            >
              <User class="w-4 h-4" />
              <span class="hidden sm:inline">{{ currentUser.nickname }}</span>
            </button>

            <div
              v-if="isDropdownOpen"
              ref="dropdownRef"
              class="absolute w-full bg-white rounded-md shadow-lg py-1 z-[100] border border-gray-200"
            >
              <a
                href="#"
                @click.prevent="
                  $emit('myPageClick');
                  isDropdownOpen = false;
                "
                class="flex items-center px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
              >
                <User class="w-4 h-4 mr-2" />
                My Page
              </a>
              <a
                href="#"
                @click.prevent="handleLogout"
                class="flex items-center px-4 py-2 text-sm text-red-600 hover:bg-gray-100"
              >
                <LogOut class="w-4 h-4 mr-2" />
                로그아웃
              </a>
            </div>
          </div>

          <!-- 알림 버튼 -->
          <button
            v-if="isLoggedIn"
            @click="openNotifications"
            class="p-2 rounded-lg transition-all relative group"
            :class="unreadCount > 0 ? 'text-purple-600 bg-purple-50' : 'text-gray-600 hover:bg-gray-100'"
            title="알림"
          >
            <Bell 
              class="w-5 h-5 transition-transform" 
              :class="{ 'animate-bounce': unreadCount > 0 }"
            />
            
            <span 
              v-if="unreadCount > 0" 
              class="absolute top-1 right-1 flex h-3 w-3"
            >
              <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-red-400 opacity-75"></span>
              <span class="relative inline-flex rounded-full h-3 w-3 bg-red-500 border-2 border-white"></span>
            </span>
          </button>

          <button
            v-else
            @click="$emit('myPageClick')"
            class="flex items-center gap-2 px-4 py-2 rounded-lg border border-gray-300 hover:bg-gray-50 transition-all"
          >
            <User class="w-4 h-4" />
            <span class="hidden sm:inline">로그인</span>
          </button>
        </div>
      </div>
    </div>

    <NotificationListModal
      :isOpen="isInvitesModalOpen"
      @close="isInvitesModalOpen = false"
      @updated="handleInvitationUpdate"
    />
  </nav>
</template>
