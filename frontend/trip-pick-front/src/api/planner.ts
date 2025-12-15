
import axios from "axios";
import type { TravelPlan } from "../types/planner";

const api = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api",
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
});

/**
 * 여행 계획 생성 (저장)
 */
export const createTravelPlan = (plan: TravelPlan) => {
    return api.post("/plans", plan);
};

/**
 * 여행 계획 수정
 */
export const updateTravelPlan = (planId: string, plan: TravelPlan) => {
    return api.put(`/plans/${planId}`, plan);
};

/**
 * 여행 계획 상세 조회
 */
export const getTravelPlan = (planId: string) => {
    return api.get(`/plans/${planId}`);
};
