import { defineStore } from "pinia";
import { ref } from "vue";

export const usePlannerStore = defineStore("planner", () => {
  // AI 생성 데이터 임시 저장용
  const pendingAiPlan = ref<any>(null);

  const setPendingAiPlan = (plan: any) => {
    pendingAiPlan.value = plan;
  };

  const clearPendingAiPlan = () => {
    pendingAiPlan.value = null;
  };

  return {
    pendingAiPlan,
    setPendingAiPlan,
    clearPendingAiPlan,
  };
});
