import { localAxios } from "../utils/http-commons";
import type { TravelPlan } from "../types/planner";

const local = localAxios();

// 여행 계획 생성
const createTravelPlan = (plan: TravelPlan) => {
  return local.post("/plans", plan);
};

// 여행 계획 수정
const updateTravelPlan = (planId: string, plan: TravelPlan) => {
  return local.put(`/plans/${planId}`, plan);
};

// 여행 계획 상세 조회
const getTravelPlanDetail = (planId: string) => {
  return local.get(`/plans/${planId}`);
};

// 내 여행 계획 목록 조회
const listMyPlans = () => {
  return local.get("/plans/my");
};

// 공개 여행 계획 목록 조회 (커뮤니티)
const getPublicPlans = (params?: { keyword?: string; sort?: string }) => {
  return local.get("/plans/public", { params });
};

// 여행 계획 Fork (복사)
const forkTravelPlan = (planId: string) => {
  return local.post(`/plans/${planId}/fork`);
};

// 여행 계획 삭제
const deleteTravelPlan = (planId: string) => {
  return local.delete(`/plans/${planId}`);
};

// 조회수 증가
const increaseViewCount = (planId: string) => {
  return local.post(`/plans/${planId}/view`);
};

// 좋아요 토글
const toggleLike = (planId: string) => {
  return local.post(`/plans/${planId}/like`);
};

export {
  createTravelPlan,
  updateTravelPlan,
  getTravelPlanDetail,
  listMyPlans,
  getPublicPlans,
  forkTravelPlan,
  deleteTravelPlan,
  increaseViewCount,
  toggleLike,
};
