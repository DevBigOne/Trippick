<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { Plus, MapPin, Edit, Trash2, FileText } from "lucide-vue-next";
import Modal from "../../components/Modal.vue";
import type { TravelPlan } from "../../types/planner";

const router = useRouter();

const emit = defineEmits<{
  (e: "createNew"): void;
}>();

const deleteConfirmId = ref<string | null>(null);

// Mock 데이터 (백엔드 연동 시 API로 교체)
// Mock 데이터 (백엔드 연동 시 API로 교체)
const myPlans = ref<TravelPlan[]>([
  {
    id: "1",
    title: "제주도 가족 여행 🏖️",
    description: "아이들과 함께하는 제주도 힐링 여행",
    thumbnailUrl:
      "https://images.unsplash.com/photo-1654785189827-70828f7ab80a?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxqZWp1JTIwaXNsYW5kJTIwYmVhY2h8ZW58MXx8fHwxNzYzMzA3ODc1fDA&ixlib=rb-4.1.0&q=80&w=1080",
    days: Array(4).fill({ places: Array(3).fill({}) }), // Mock: 3 places/day * 4 days = 12 places
    totalCost: 1500000,
    tags: ["제주도", "가족여행", "힐링"],
    startDate: "2025-11-20",
    endDate: "2025-11-23",
    createdAt: "2025-11-15",
    updatedAt: "2025-11-17",
  },
  {
    id: "2",
    title: "부산 맛집 투어 🍜",
    description: "부산 현지인 추천 맛집 탐방",
    thumbnailUrl:
      "https://images.unsplash.com/photo-1701951710448-4a9f9a4fb271?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxidXNhbiUyMGZvb2QlMjBzdHJlZXR8ZW58MXx8fHwxNzYzMzA3ODc2fDA&ixlib=rb-4.1.0&q=80&w=1080",
    days: Array(2).fill({ places: Array(4).fill({}) }), // Mock: 4 places/day * 2 days = 8 places
    totalCost: 500000,
    tags: ["부산", "맛집", "미식"],
    startDate: "2025-12-01",
    endDate: "2025-12-02",
    createdAt: "2025-11-10",
    updatedAt: "2025-11-16",
  },
]);

const getPlaceCount = (plan: TravelPlan) => {
  return plan.days.reduce((acc, day) => acc + day.places.length, 0);
};

const handleDelete = (planId: string) => {
  // 백엔드 API 호출
  console.log("삭제:", planId);
  myPlans.value = myPlans.value.filter((p) => p.id !== planId);
  deleteConfirmId.value = null;
};

const handleCreateNew = () => {
  router.push("/planner/new");
};

const handleViewPlan = (planId: string) => {
  router.push(`/plans/${planId}`);
};

const handleSelectPlan = (planId: string) => {
  router.push(`/planner/${planId}`);
};
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Empty State -->
    <div v-if="myPlans.length === 0" class="py-16">
      <div
        class="bg-gradient-to-br from-white via-purple-50/30 to-blue-50/30 rounded-lg shadow-xl border-0 p-6 flex flex-col items-center justify-center py-16"
      >
        <div
          class="w-24 h-24 rounded-full bg-gradient-to-br from-blue-100 to-purple-100 flex items-center justify-center mb-6"
        >
          <FileText class="w-12 h-12 text-purple-600" />
        </div>
        <h2 class="text-2xl mb-3 text-center font-semibold">
          아직 여행 계획이 없어요
        </h2>
        <p class="text-gray-600 text-center mb-8 max-w-md">
          첫 여행 계획을 만들어보세요! 장소, 예산, 일정을 자유롭게 추가하고
          관리할 수 있어요 ✨
        </p>
        <button
          @click="handleCreateNew"
          class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white hover:from-blue-600 hover:to-purple-700 shadow-lg hover:shadow-xl h-11 px-8"
        >
          <Plus class="w-5 h-5 mr-2" />
          새 여행 계획 만들기
        </button>
      </div>
    </div>

    <div v-else>
      <!-- Header -->
      <div class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <div>
            <h1 class="text-3xl mb-2 font-bold">내 여행 계획</h1>
            <p class="text-gray-600">
              총
              <span class="text-purple-600 font-semibold"
                >{{ myPlans.length }}개</span
              >의 여행 계획이 있어요
            </p>
          </div>
          <button
            @click="handleCreateNew"
            class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white hover:from-blue-600 hover:to-purple-700 shadow-lg hover:shadow-xl h-11 px-8"
          >
            <Plus class="w-5 h-5 mr-2" />
            새 계획 만들기
          </button>
        </div>
      </div>

      <!-- 계획 목록 -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="plan in myPlans"
          :key="plan.id"
          class="group bg-white rounded-lg border border-gray-200 shadow-md overflow-hidden hover:shadow-xl transition-all hover:-translate-y-1 cursor-pointer"
          @click="plan.id && handleViewPlan(plan.id)"
        >
          <!-- 썸네일 -->
          <div
            v-if="plan.thumbnailUrl"
            class="relative w-full h-48 overflow-hidden bg-gradient-to-br from-blue-100 to-purple-100"
          >
            <img
              :src="plan.thumbnailUrl"
              :alt="plan.title"
              class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-300"
            />
            <!-- 액션 버튼 오버레이 -->
            <div
              class="absolute inset-0 bg-black/0 group-hover:bg-black/40 transition-all flex items-center justify-center gap-2 opacity-0 group-hover:opacity-100"
            >
              <button
                @click.stop="plan.id && handleSelectPlan(plan.id)"
                class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-white/90 backdrop-blur-sm hover:bg-white h-9 px-3"
              >
                <Edit class="w-4 h-4 mr-2" />
                편집
              </button>
              <button
                @click.stop="deleteConfirmId = plan.id || null"
                class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-white/90 backdrop-blur-sm hover:bg-red-50 hover:text-red-600 hover:border-red-300 h-9 px-3"
              >
                <Trash2 class="w-4 h-4 mr-2" />
                삭제
              </button>
            </div>
          </div>
          <div
            v-else
            class="w-full h-48 bg-gradient-to-br from-blue-100 to-purple-100 flex items-center justify-center"
          >
            <FileText class="w-16 h-16 text-purple-300" />
          </div>

          <div class="p-6 pb-3">
            <h3 class="text-lg font-semibold line-clamp-1 mb-1">
              {{ plan.title }}
            </h3>
            <p
              v-if="plan.description"
              class="text-sm text-gray-500 line-clamp-2 mb-4"
            >
              {{ plan.description }}
            </p>
          </div>

          <div class="px-6 pb-6 space-y-3">
            <!-- 태그 -->
            <div class="flex flex-wrap gap-1">
              <span
                v-for="tag in plan.tags.slice(0, 3)"
                :key="tag"
                class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-transparent bg-secondary text-secondary-foreground hover:bg-secondary/80 bg-gray-100 text-gray-800"
              >
                {{ tag }}
              </span>
              <span
                v-if="plan.tags.length > 3"
                class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-transparent bg-secondary text-secondary-foreground hover:bg-secondary/80 bg-gray-100 text-gray-800"
              >
                +{{ plan.tags.length - 3 }}
              </span>
            </div>

            <!-- 통계 -->
            <div class="grid grid-cols-2 gap-3 pt-3 border-t border-gray-100">
              <div class="flex items-center gap-2 text-sm text-gray-600">
                <MapPin class="w-4 h-4" />
                <span>{{ getPlaceCount(plan) }}개 장소</span>
              </div>
              <div class="flex items-center gap-2 text-sm text-gray-600">
                <span class="text-base font-semibold">₩</span>
                <span>{{ (plan.totalCost / 10000).toFixed(0) }}만원</span>
              </div>
            </div>

            <!-- 날짜 정보 -->
            <div class="text-xs text-gray-500 pt-2">
              최근 수정:
              {{
                plan.updatedAt
                  ? new Date(plan.updatedAt).toLocaleDateString("ko-KR")
                  : "-"
              }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 삭제 확인 모달 -->
    <Modal
      :is-open="!!deleteConfirmId"
      title="여행 계획을 삭제하시겠습니까?"
      description="이 작업은 되돌릴 수 없습니다. 계획에 포함된 모든 장소와 정보가 영구적으로 삭제됩니다."
      @close="deleteConfirmId = null"
    >
      <div class="flex justify-end gap-3 mt-6">
        <button
          @click="deleteConfirmId = null"
          class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium hover:bg-gray-50"
        >
          취소
        </button>
        <button
          @click="deleteConfirmId && handleDelete(deleteConfirmId)"
          class="px-4 py-2 bg-red-600 text-white rounded-md text-sm font-medium hover:bg-red-700"
        >
          삭제
        </button>
      </div>
    </Modal>
  </div>
</template>
