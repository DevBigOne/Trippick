<script setup lang="ts">
import { Map, Users, Home, User, LogOut } from "lucide-vue-next";
import { ref, computed } from "vue";
import { useRoute } from "vue-router";
import { useUserStore } from "@/stores/user";
import { storeToRefs } from "pinia";

const emit = defineEmits<{
  (e: "navigate", page: string): void;
  (e: "myPageClick"): void;
}>();

const userStore = useUserStore();
const { currentUser, isLoggedIn } = storeToRefs(userStore);

const route = useRoute();
const currentPage = computed(() => route.name as string);

const navItems = [
  { id: "home", label: "홈", icon: Home },
  { id: "planner", label: "여행 플래너", icon: Map },
  { id: "community", label: "커뮤니티", icon: Users },
];

const isDropdownOpen = ref(false);

const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value;
};

const handleLogout = () => {
  userStore.logout();
  isDropdownOpen.value = false;
  // Optional: redirect to home page after logout
  emit("navigate", "home");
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

          <div v-if="isLoggedIn && currentUser" class="relative">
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
              class="absolute right-0 mt-2 w-56 bg-white rounded-md shadow-lg py-1 z-[100] border border-gray-200"
            >
              <div class="px-4 py-2 border-b border-gray-100">
                <p class="text-sm font-medium text-gray-900">
                  {{ currentUser.nickname }}
                </p>
                <p class="text-xs text-gray-500 truncate">
                  {{ currentUser.username }}
                </p>
              </div>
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
  </nav>
</template>
