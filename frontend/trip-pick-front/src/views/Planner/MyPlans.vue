<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { Plus, MapPin, Edit, Trash2, FileText, LogOut } from "lucide-vue-next";
import Modal from "../../components/Modal.vue";
import type { TravelPlan } from "../../types/planner";
import { listMyPlans, deleteTravelPlan, leaveTravelPlan } from "@/api/planner";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();

const emit = defineEmits<{
  createNew: [];
}>();

const deleteConfirmId = ref<string | null>(null);
const isDeleting = ref(false);
const deleteActionType = ref<"DELETE" | "LEAVE">("DELETE"); // 삭제 유형

const myPlans = ref<TravelPlan[]>([]);

// 데이터 로드 함수
const fetchMyPlans = async () => {
  try {
    const { data } = await listMyPlans();
    // API 응답에 userId가 포함되어 있어야 함
    myPlans.value = data;
  } catch (error) {
    console.error("내 여행 계획 로드 실패:", error);
  }
};

// 컴포넌트 마운트 시 데이터 요청
onMounted(() => {
  fetchMyPlans();
});

const confirmDelete = (plan: any) => {
  deleteConfirmId.value = plan.id;
  // 내가 작성자면 DELETE, 아니면 LEAVE
  if (plan.userId === userStore.currentUser?.id) {
    deleteActionType.value = "DELETE";
  } else {
    deleteActionType.value = "LEAVE";
  }
};

const handleDelete = async () => {
  if (isDeleting.value || !deleteConfirmId.value) return;
  isDeleting.value = true;
  
  try {
    if (deleteActionType.value === "DELETE") {
      await deleteTravelPlan(deleteConfirmId.value);
    } else {
      await leaveTravelPlan(deleteConfirmId.value);
    }
    
    // 목록 갱신
    myPlans.value = myPlans.value.filter((p) => p.id !== deleteConfirmId.value);
    deleteConfirmId.value = null;
  } catch (error) {
    console.error("처리 실패:", error);
    alert("오류가 발생했습니다.");
  } finally {
    isDeleting.value = false;
  }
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
          <!-- 썸네일 및 오버레이 컨테이너 -->
          <div
            class="relative w-full h-48 overflow-hidden bg-gradient-to-br from-blue-100 to-purple-100"
          >
            <!-- 이미지 -->
            <img
              v-if="plan.thumbnailUrl"
              :src="plan.thumbnailUrl"
              :alt="plan.title"
              class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-300"
            />
            <!-- 대체 아이콘 (이미지 없을 때) -->
            <div v-else class="w-full h-full flex items-center justify-center">
              <FileText class="w-16 h-16 text-purple-300" />
            </div>

            <!-- 액션 버튼 오버레이 (공통) -->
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
                @click.stop="plan.id && confirmDelete(plan)"
                class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-white/90 backdrop-blur-sm hover:bg-red-50 hover:text-red-600 hover:border-red-300 h-9 px-3"
              >
                <Trash2 v-if="plan.userId === userStore.currentUser?.id" class="w-4 h-4 mr-2" />
                <LogOut v-else class="w-4 h-4 mr-2" />
                {{ plan.userId === userStore.currentUser?.id ? '삭제' : '나가기' }}
              </button>
            </div>
          </div>

          <div class="p-6 pb-3">
            <h3 class="text-lg font-bold line-clamp-1 mb-1 flex items-center gap-2 h-8">
              <!-- Shared Badge -->
              <span v-if="plan.userId !== userStore.currentUser?.id" class="flex-shrink-0 inline-flex items-center justify-center rounded-md bg-purple-100 px-2.5 py-1 text-xs font-black text-purple-700 uppercase tracking-wider">
                Shared
              </span>
              <!-- Fork Badge -->
              <span v-else-if="plan.title.startsWith('[Fork]')" class="flex-shrink-0 inline-flex items-center justify-center rounded-md bg-blue-100 px-2.5 py-1 text-xs font-black text-blue-700 uppercase tracking-wider">
                Fork
              </span>
              <!-- Title -->
              <span class="truncate align-middle">
                {{ plan.title.replace(/^\[Fork\]\s*/, '') }}
              </span>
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
                <span>{{ plan.placeCount || 0 }}개 장소</span>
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

    <!-- 삭제/나가기 확인 모달 -->
    <Modal
      :is-open="!!deleteConfirmId"
      :title="deleteActionType === 'DELETE' ? '여행 계획을 삭제하시겠습니까?' : '여행 계획에서 나가시겠습니까?'"
      :description="deleteActionType === 'DELETE' ? '이 작업은 되돌릴 수 없습니다. 계획에 포함된 모든 장소와 정보가 영구적으로 삭제됩니다.' : '목록에서 삭제되며, 다시 초대를 받아야 참여할 수 있습니다.'"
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
          @click="handleDelete"
          :disabled="isDeleting"
          class="px-4 py-2 bg-red-600 text-white rounded-md text-sm font-medium hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
        >
          <span v-if="isDeleting" class="w-4 h-4 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
          {{ isDeleting ? '처리 중...' : (deleteActionType === 'DELETE' ? '삭제' : '나가기') }}
        </button>
      </div>
    </Modal>
  </div>
</template>
