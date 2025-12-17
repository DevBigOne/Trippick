<script setup lang="ts">
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../stores/user";
import ProfileSettingsModal from '../components/ProfileSettingsModal.vue';
import {
  MapPin,
  Heart,
  GitFork,
  Calendar,
  TrendingUp,
  Award,
  Settings,
} from "lucide-vue-next";

const router = useRouter();
const userStore = useUserStore();
const isProfileModalOpen = ref(false);

// Mock Data
const myPlans = ref([
  {
    id: "1",
    title: "제주도 여름휴가",
    places: 8,
    budget: 1200000,
    status: "진행중",
    date: "2025.08.15",
  },
  {
    id: "2",
    title: "부산 주말여행",
    places: 5,
    budget: 400000,
    status: "완료",
    date: "2025.07.20",
  },
]);

const stats = [
  {
    label: "작성한 계획",
    value: "12개",
    icon: MapPin,
    color: "from-blue-500 to-cyan-500",
  },
  {
    label: "받은 좋아요",
    value: "234개",
    icon: Heart,
    color: "from-red-500 to-pink-500",
  },
  {
    label: "Fork 받은 수",
    value: "45회",
    icon: GitFork,
    color: "from-purple-500 to-indigo-500",
  },
  {
    label: "여행 일수",
    value: "67일",
    icon: Calendar,
    color: "from-green-500 to-emerald-500",
  },
];

const handleNavigate = (page: string) => {
  if (page === "planner") {
    router.push("/planner");
  }
};

const currentUser = computed(() => userStore.currentUser);
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Profile Header -->
    <div class="mb-8 overflow-hidden rounded-lg border-0 shadow-xl bg-white">
      <div
        class="h-40 bg-gradient-to-r from-blue-500 via-purple-500 to-pink-500 relative"
      >
        <div class="absolute inset-0 bg-black/10"></div>
      </div>
      <div class="relative pt-0 pb-8 px-6">
        <div
          class="flex flex-col sm:flex-row items-center sm:items-start gap-6 -mt-20 sm:-mt-16"
        >
          <div
            class="w-32 h-32 rounded-full border-4 border-white shadow-xl ring-4 ring-purple-100 overflow-hidden bg-white flex items-center justify-center"
          >
            <div
              class="w-full h-full bg-gradient-to-br from-blue-500 to-purple-600 text-white flex items-center justify-center text-3xl font-bold"
            >
              {{ currentUser?.username?.substring(0, 2) || "여행" }}
            </div>
          </div>

          <div class="flex-1 text-center sm:text-left sm:mt-16">
            <div
              class="bg-white rounded-lg p-4 shadow-md inline-block w-full sm:w-auto"
            >
              <h1 class="text-3xl font-bold mb-2">
                {{ currentUser?.username || "여행러버" }}
              </h1>
              <p class="text-gray-600 mb-3">
                {{ currentUser?.email }} | 여행을 사랑하는
                플래너
              </p>
              <div class="flex flex-wrap gap-2 justify-center sm:justify-start">
                <span
                  class="inline-flex items-center gap-1 bg-gray-100 text-gray-800 px-2.5 py-0.5 rounded-full text-xs font-medium"
                >
                  <Award class="w-3 h-3" />
                  베테랑 여행자
                </span>
                <span
                  class="inline-flex items-center gap-1 bg-gray-100 text-gray-800 px-2.5 py-0.5 rounded-full text-xs font-medium"
                >
                  <TrendingUp class="w-3 h-3" />
                  인기 크리에이터
                </span>
              </div>
            </div>
          </div>

          <div class="sm:mt-16">
            <button
              @click="isProfileModalOpen = true"
              class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-10 px-4 py-2 gap-2 shadow-sm hover:shadow-md"
            >
              <Settings class="w-4 h-4" />
              프로필 설정
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Stats Grid -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div
        v-for="(stat, index) in stats"
        :key="index"
        class="bg-white rounded-lg border-0 shadow-lg hover:shadow-xl transition-all hover:-translate-y-1 p-6"
      >
        <div class="flex flex-col items-center text-center">
          <div
            class="w-12 h-12 rounded-xl bg-gradient-to-br flex items-center justify-center mb-3"
            :class="stat.color"
          >
            <component :is="stat.icon" class="w-6 h-6 text-white" />
          </div>
          <p class="text-gray-600 mb-1">{{ stat.label }}</p>
          <p class="text-2xl font-bold">{{ stat.value }}</p>
        </div>
      </div>
    </div>

    <!-- My Plans -->
    <div class="bg-white rounded-lg border-0 shadow-lg">
      <div class="p-6 border-b border-gray-100">
        <div class="flex justify-between items-center">
          <div>
            <h2 class="text-2xl font-bold">나의 여행 계획</h2>
            <p class="text-gray-500 mt-1">작성하고 관리 중인 여행 계획들</p>
          </div>
          <button
            @click="handleNavigate('planner')"
            class="bg-gradient-to-r from-blue-500 to-purple-600 hover:from-blue-600 hover:to-purple-700 text-white font-medium py-2 px-4 rounded-md transition-colors"
          >
            새 계획 만들기
          </button>
        </div>
      </div>
      <div class="p-6">
        <div class="space-y-4">
          <div
            v-for="plan in myPlans"
            :key="plan.id"
            class="bg-white border rounded-lg hover:shadow-md transition-shadow cursor-pointer p-6"
          >
            <div class="flex items-center justify-between">
              <div class="flex-1">
                <div class="flex items-center gap-3 mb-2">
                  <h3 class="text-xl font-semibold">{{ plan.title }}</h3>
                  <span
                    class="inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2"
                    :class="
                      plan.status === '진행중'
                        ? 'bg-primary text-primary-foreground hover:bg-primary/80 bg-black text-white'
                        : 'bg-secondary text-secondary-foreground hover:bg-secondary/80 bg-gray-100 text-gray-800'
                    "
                  >
                    {{ plan.status }}
                  </span>
                </div>
                <div class="flex gap-4 text-gray-600">
                  <div class="flex items-center gap-1">
                    <MapPin class="w-4 h-4" />
                    <span>{{ plan.places }}개 장소</span>
                  </div>
                  <div class="flex items-center gap-1">
                    <span class="text-lg font-semibold">₩</span>
                    <span>{{ (plan.budget / 10000).toFixed(0) }}만원</span>
                  </div>
                  <div class="flex items-center gap-1">
                    <Calendar class="w-4 h-4" />
                    <span>{{ plan.date }}</span>
                  </div>
                </div>
              </div>
              <button
                class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-9 px-4 py-2"
              >
                편집
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <ProfileSettingsModal 
      :isOpen="isProfileModalOpen" 
      @close="isProfileModalOpen = false"
    />
  </div>
</template>
