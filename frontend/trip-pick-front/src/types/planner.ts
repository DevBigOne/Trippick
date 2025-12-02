export interface Place {
  id: string;
  name: string;
  type: "attraction" | "accommodation" | "restaurant" | "activity";
  location: string;
  budget: number;
  notes: string;
  tags: string[];
  coordinates?: { lat: number; lng: number };
}

export interface TravelPlan {
  id: string;
  title: string;
  description?: string;
  thumbnailUrl?: string;
  places: number; // 장소 개수 (목록 표시용)
  budget: number; // 총 예산 (목록 표시용)
  tags: string[];
  createdAt: string;
  updatedAt: string;
  placeList?: Place[]; // 상세 데이터
}
