import { localAxios } from "../utils/http-commons";

const local = localAxios();

export interface AiItineraryRequest {
    destination: string;
    duration: number;
    companions: string;
    style: string[];
}

export interface AiPlace {
    name: string;
    address: string;
    memo: string;
    contentId?: number;
    contentTypeId?: number;
    latitude?: number;
    longitude?: number;
    imageUrl?: string;
}

export interface DayPlan {
    dayNumber: number;
    title: string;
    places: AiPlace[];
}

export interface AiItineraryResponse {
    title: string;
    description: string;
    days: DayPlan[];
}

// AI 여행 코스 생성 요청
export function generateItinerary(request: AiItineraryRequest) {
    return local.post<AiItineraryResponse>("/api/ai/itinerary", request);
}
