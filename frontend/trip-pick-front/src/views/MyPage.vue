<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useUserStore } from "../stores/user";
import ProfileSettingsModal from "../components/ProfileSettingsModal.vue";
import {
  MapPin,
  Heart,
  GitFork,
  Calendar,
  Settings,
} from "lucide-vue-next";

onMounted(() => {
  userStore.fetchUser();
});

const userStore = useUserStore();
const isProfileModalOpen = ref(false);
const currentUser = computed(() => userStore.currentUser);

const stats = computed(() => [
  {
    label: "작성한 계획",
    value: currentUser.value?.planCount || 0,
    icon: MapPin,
    hoverClass: "hover:border-blue-100 hover:shadow-blue-500/10",
    iconHoverClass: "group-hover:text-blue-600"
  },
  {
    label: "받은 좋아요",
    value: currentUser.value?.totalLikes || 0,
    icon: Heart,
    hoverClass: "hover:border-red-100 hover:shadow-red-500/10",
    iconHoverClass: "group-hover:text-red-500"
  },
  {
    label: "FORK",
    value: currentUser.value?.totalForks || 0,
    icon: GitFork,
    hoverClass: "hover:border-amber-100 hover:shadow-amber-500/10",
    iconHoverClass: "group-hover:text-amber-500"
  },
  {
    label: "여행 일수",
    value: currentUser.value?.totalTravelDays || 0,
    icon: Calendar,
    hoverClass: "hover:border-green-100 hover:shadow-green-500/10",
    iconHoverClass: "group-hover:text-green-500"
  },
]);
</script>

<template>
  <div class="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
    <!-- Profile Card Container -->
    <div class="bg-white rounded-[2rem] shadow-sm border border-slate-100 overflow-hidden">
      
      <!-- Banner Image -->
      <div class="h-48 bg-slate-900 relative">
        <div class="absolute inset-0 bg-gradient-to-r from-slate-900 to-slate-800"></div>
        <!-- Optional pattern or image here -->
      </div>

      <!-- Content Area -->
      <div class="px-8 pb-8">
        <div class="flex flex-col md:flex-row items-start gap-6 relative">
          
          <!-- Avatar (Overlapping) -->
          <div class="-mt-16 md:-mt-20 shrink-0">
            <div class="w-32 h-32 md:w-40 md:h-40 rounded-full border-[6px] border-white shadow-xl bg-white overflow-hidden flex items-center justify-center">
              <img
                v-if="currentUser?.profileImage"
                :src="currentUser.profileImage"
                alt="Profile"
                class="w-full h-full object-cover"
              />
              <div v-else class="w-full h-full bg-slate-100 flex items-center justify-center text-4xl font-bold text-slate-400">
                {{ currentUser?.nickname?.substring(0, 1) }}
              </div>
            </div>
          </div>

          <!-- User Info & Action -->
          <div class="flex-1 w-full pt-2 md:pt-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <h1 class="text-3xl font-black text-slate-900 tracking-tight break-all leading-tight">
                {{ currentUser?.nickname }}
              </h1>
              <p class="text-slate-500 font-medium text-lg no-select">@{{ currentUser?.username }}</p>
            </div>
            
            <button
              @click="isProfileModalOpen = true"
              class="flex items-center gap-2 px-5 py-2.5 rounded-full border border-slate-200 text-slate-700 font-bold text-sm hover:bg-slate-50 hover:text-slate-900 transition-all shadow-sm"
            >
              <Settings class="w-4 h-4" />
              프로필 편집
            </button>
          </div>
        </div>

        <!-- Stats Grid (Separated for clarity) -->
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mt-10 pt-10 border-t border-slate-100">
          <div 
            v-for="(stat, index) in stats" 
            :key="index"
            class="p-4 rounded-2xl bg-slate-50 hover:bg-white hover:shadow-md transition-all border border-transparent group"
            :class="stat.hoverClass"
          >
            <div class="flex items-center gap-2 mb-2 text-slate-400">
              <component :is="stat.icon" class="w-4 h-4 transition-colors" :class="stat.iconHoverClass" />
              <span class="text-[11px] font-black uppercase tracking-widest">{{ stat.label }}</span>
            </div>
            <p class="text-2xl md:text-3xl font-black text-slate-900 tracking-tighter">
              {{ typeof stat.value === 'number' ? stat.value.toLocaleString() : stat.value }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- Additional sections like 'My Recent Activities' can be added here -->
    
    <ProfileSettingsModal
      :isOpen="isProfileModalOpen"
      @close="isProfileModalOpen = false"
    />
  </div>
</template>
