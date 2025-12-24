// 개별 장소 정보
export interface Place {
  id: string; // 프론트엔드 관리용 UUID (목록 순서 변경 및 삭제 시 Key로 사용)
  contentId: string; // 외부 API 고유 ID (TourAPI contentId 또는 no)
  name: string; // 장소명
  contentTypeId: number; // 관광지 타입 ID (12:관광지, 39:음식점, 32:숙박 등)
  address: string; // 장소 주소
  latitude: number; // 위도 (y좌표)
  longitude: number; // 경도 (x좌표)
  imageUrl?: string; // 대표 이미지 URL

  // 사용자가 입력하는 추가 정보
  memo?: string; // 장소에 대한 간단한 메모
  cost?: number; // 예상 비용 (가계부 기능 연동)
  startTime?: string; // 방문 예정 시간 (HH:MM 포맷)
  duration?: number; // 예상 체류 시간 (분 단위)
  tags: string[]; // 장소별 키워드/태그
  dayNumber?: number; // DB 연동용: 몇 번째 날인지
  orderIndex?: number; // DB 연동용: 몇 번째 순서인지
}

// 하루 일정 정보
export interface DayPlan {
  dayNumber: number; // 일차 (1, 2, 3...)
  date: string; // 날짜 (YYYY-MM-DD)
  title: string; // 일정 소제목 (예: "제주 도착, 흑돼지 파티")
  places: Place[]; // 해당 방문할 장소 목록 (순서가 있는 배열)
  isCollapsed?: boolean; // UI용: 해당 Day 카드를 접었는지 여부
}

// 전체 여행 계획
export interface TravelPlan {
  id?: string; // 서버 DB 저장 후 발급되는 고유 ID
  title: string; // 여행 계획 제목
  description?: string; // 여행 설명
  thumbnailUrl?: string; // 커버 이미지 URL
  startDate: string; // 여행 시작일 (YYYY-MM-DD)
  endDate: string; // 여행 종료일 (YYYY-MM-DD)

  // 통계 및 메타 데이터
  totalCost: number; // 총 예상 비용 (각 장소 cost 합계)
  tags: string[]; // 여행 테마 태그 (예: #힐링, #우정여행)

  // 날짜별 상세 일정 (핵심 데이터)
  days: DayPlan[];

  createdAt?: string; // 생성일
  updatedAt?: string; // 수정일
  placeCount?: number; // 백엔드에서 오는 장소 개수 필드
  userId?: number; // 작성자 ID
}
