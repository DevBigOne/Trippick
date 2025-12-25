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
const listMyPlans = (params?: { keyword?: string; sort?: string; page?: number; size?: number }) => {
  return local.get("/plans/my", { params });
};

// 공개 여행 계획 목록 조회 (커뮤니티)
const getPublicPlans = (params?: {
  page: number;
  size: number;
  keyword?: string;
  sort?: string;
}) => {
  return local.get("/plans/public", { params });
};

// 인기 태그 목록 조회
const getPopularTags = () => {
  return local.get("/plans/tags/popular");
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

// 여행 계획 나가기 (멤버)
const leaveTravelPlan = (planId: string) => {
  return local.delete(`/plans/${planId}/members/me`);
};

// --- 협업 멤버 관련 ---

// 사용자 검색 (아이디로)
const searchUserByUsername = (username: string) => {
  return local.get(`/users/search?username=${username}`);
};

// 사용자 검색 (닉네임으로)
const searchUserByNickname = (nickname: string) => {
  return local.get(`/users/search?nickname=${nickname}`);
};

// 멤버 초대
const inviteMember = (planId: string, userId: string) => {
  return local.post(`/plans/${planId}/invite/${userId}`);
};

// 내 초대 목록 조회
const getMyInvitations = () => {
  return local.get("/invitations/me");
};

// 초대 응답 (수락/거절)
const respondInvitation = (
  memberId: string,
  status: "ACCEPTED" | "REJECTED"
) => {
  return local.post(`/invitations/${memberId}/respond`, { status });
};

// 인기 여행 계획 Top 5 조회 (Hot Plans)
const getHotPlans = () => {
  return local.get("/plans/hot");
};

// 계획 멤버 목록 조회
const getPlanMembers = (planId: string) => {
  return local.get(`/plans/${planId}/members`);
};

// 계획 멤버 삭제
const removeMember = (planId: string, userId: number) => {
  return local.delete(`/plans/${planId}/members/${userId}`);
};

export {
  createTravelPlan,
  updateTravelPlan,
  getTravelPlanDetail,
  listMyPlans,
  getPublicPlans,
  getHotPlans,
  forkTravelPlan,
  deleteTravelPlan,
  increaseViewCount,
  toggleLike,
  leaveTravelPlan,
  searchUserByUsername,
  searchUserByNickname,
  inviteMember,
  getMyInvitations,
  respondInvitation,
  getPlanMembers,
  removeMember,
  getPopularTags,
};
