// API 기본 설정
// const API_BASE_URL =
//   (typeof import.meta !== "undefined" && import.meta.env?.VITE_API_BASE_URL) ||
//   "https://api.trippick.com";

// API 엔드포인트
export const API_ENDPOINTS = {
  HOT_PLACES: "/api/hot-places",
  HOT_PLACES_RANKING: "/api/hot-places/ranking",
  HOT_PLACES_STATS: "/api/hot-places/stats",
};

// 핫플레이스 데이터 타입
export interface HotPlace {
  id?: string;
  name: string;
  location: string;
  lat: number;
  lng: number;
  count: number;
  tags: string[];
  travelPlans: string[];
  description?: string;
  type?: string;
  rating?: number;
  changeRate?: number; // 변동률 (%)
  rank?: number; // 순위
  previousRank?: number; // 이전 순위
}

// 핫플레이스 통계 타입
export interface HotPlacesStats {
  totalPlans: number;
  totalPlaces: number;
  lastUpdated: string;
  topRegion: string;
}

// API 응답 타입
export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  lastUpdated?: string;
}

/**
 * 핫플레이스 목록 가져오기
 */
export async function fetchHotPlaces(): Promise<HotPlace[]> {
  try {
    // TODO: 실제 API 연결 시 주석 해제
    // const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.HOT_PLACES}`, {
    //   method: 'GET',
    //   headers: {
    //     'Content-Type': 'application/json',
    //   },
    // });

    // if (!response.ok) {
    //   throw new Error('Failed to fetch hot places');
    // }

    // const result: ApiResponse<HotPlace[]> = await response.json();
    // return result.data;

    // Mock 데이터 (개발용)
    console.log("[API] Fetching hot places from server...");
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(getMockHotPlaces());
      }, 500); // 네트워크 지연 시뮬레이션
    });
  } catch (error) {
    console.error("Error fetching hot places:", error);
    // 에러 발생 시 빈 배열 반환 또는 캐시된 데이터 사용
    return getMockHotPlaces();
  }
}

/**
 * 핫플레이스 순위 가져오기
 */
export async function fetchHotPlacesRanking(
  limit: number = 16
): Promise<HotPlace[]> {
  try {
    // TODO: 실제 API 연결 시 주석 해제
    // const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.HOT_PLACES_RANKING}?limit=${limit}`, {
    //   method: 'GET',
    //   headers: {
    //     'Content-Type': 'application/json',
    //   },
    // });

    // if (!response.ok) {
    //   throw new Error('Failed to fetch hot places ranking');
    // }

    // const result: ApiResponse<HotPlace[]> = await response.json();
    // return result.data;

    // Mock 데이터 (개발용)
    console.log(
      `[API] Fetching top ${limit} hot places ranking from server...`
    );
    return new Promise((resolve) => {
      setTimeout(() => {
        const places = getMockHotPlaces();
        // 순위 정보 추가
        const ranked = places.slice(0, limit).map((place, index) => ({
          ...place,
          rank: index + 1,
          previousRank: index + 1 + Math.floor(Math.random() * 3) - 1, // -1, 0, +1
          changeRate: Math.random() * 20 - 10, // -10% ~ +10%
        }));
        resolve(ranked);
      }, 500);
    });
  } catch (error) {
    console.error("Error fetching hot places ranking:", error);
    return [];
  }
}

/**
 * 핫플레이스 통계 가져오기
 */
export async function fetchHotPlacesStats(): Promise<HotPlacesStats> {
  try {
    // TODO: 실제 API 연결 시 주석 해제
    // const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.HOT_PLACES_STATS}`, {
    //   method: 'GET',
    //   headers: {
    //     'Content-Type': 'application/json',
    //   },
    // });

    // if (!response.ok) {
    //   throw new Error('Failed to fetch hot places stats');
    // }

    // const result: ApiResponse<HotPlacesStats> = await response.json();
    // return result.data;

    // Mock 데이터 (개발용)
    console.log("[API] Fetching hot places stats from server...");
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          totalPlans: 1248,
          totalPlaces: 156,
          lastUpdated: new Date().toISOString(),
          topRegion: "제주특별자치도",
        });
      }, 300);
    });
  } catch (error) {
    console.error("Error fetching hot places stats:", error);
    return {
      totalPlans: 0,
      totalPlaces: 0,
      lastUpdated: new Date().toISOString(),
      topRegion: "",
    };
  }
}

/**
 * Mock 데이터 생성 (개발용)
 */
function getMockHotPlaces(): HotPlace[] {
  return [
    {
      name: "성산일출봉",
      location: "제주특별자치도 서귀포시",
      lat: 33.4592,
      lng: 126.9425,
      count: 45,
      tags: ["자연", "일출", "유네스코"],
      travelPlans: ["제주 3박4일", "제주 동부 투어"],
    },
    {
      name: "한라산",
      location: "제주특별자치도",
      lat: 33.3617,
      lng: 126.5292,
      count: 38,
      tags: ["등산", "자연", "국립공원"],
      travelPlans: ["제주 완전정복", "한라산 등반"],
    },
    {
      name: "협재해수욕장",
      location: "제주특별자치도 제주시",
      lat: 33.3942,
      lng: 126.2397,
      count: 32,
      tags: ["해변", "액티비티", "가족"],
      travelPlans: ["제주 서부 해안", "제주 힐링"],
    },
    {
      name: "우도",
      location: "제주특별자치도 제주시",
      lat: 33.5008,
      lng: 126.9544,
      count: 28,
      tags: ["섬", "자전거", "해산물"],
      travelPlans: ["우도 당일치기", "제주 섬투어"],
    },
    {
      name: "해운대 해수욕장",
      location: "부산광역시 해운대구",
      lat: 35.1587,
      lng: 129.1603,
      count: 52,
      tags: ["해변", "도심", "축제"],
      travelPlans: ["부산 2박3일", "부산 해안 투어"],
    },
    {
      name: "광안리 해수욕장",
      location: "부산광역시 수영구",
      lat: 35.1532,
      lng: 129.1189,
      count: 41,
      tags: ["야경", "해변", "맛집"],
      travelPlans: ["부산 야경", "광안리 맛집투어"],
    },
    {
      name: "감천문화마을",
      location: "부산광역시 사하구",
      lat: 35.0976,
      lng: 129.0104,
      count: 35,
      tags: ["문화", "사진", "예술"],
      travelPlans: ["부산 문화여행", "감천마을 투어"],
    },
    {
      name: "남산타워",
      location: "서울특별시 용산구",
      lat: 37.5512,
      lng: 126.9882,
      count: 67,
      tags: ["야경", "전망", "랜드마크"],
      travelPlans: ["서울 1박2일", "서울 야경투어"],
    },
    {
      name: "한강공원",
      location: "서울특별시 영등포구",
      lat: 37.5294,
      lng: 126.9368,
      count: 58,
      tags: ["공원", "자전거", "피크닉"],
      travelPlans: ["한강 피크닉", "서울 여의도"],
    },
    {
      name: "북악스카이웨이",
      location: "서울특별시 종로구",
      lat: 37.6015,
      lng: 126.9816,
      count: 43,
      tags: ["드라이브", "전망", "야경"],
      travelPlans: ["서울 드라이브", "북악산 투어"],
    },
    {
      name: "불국사",
      location: "경상북도 경주시",
      lat: 35.7898,
      lng: 129.332,
      count: 39,
      tags: ["문화재", "사찰", "유네스코"],
      travelPlans: ["경주 역사여행", "불국사 투어"],
    },
    {
      name: "석굴암",
      location: "경상북도 경주시",
      lat: 35.7948,
      lng: 129.3471,
      count: 34,
      tags: ["문화재", "불교", "유네스코"],
      travelPlans: ["경주 문화유산", "석굴암 방문"],
    },
    {
      name: "첨성대",
      location: "경상북도 경주시",
      lat: 35.8347,
      lng: 129.2194,
      count: 31,
      tags: ["역사", "천문", "야경"],
      travelPlans: ["경주 야경", "경주 도심투어"],
    },
    {
      name: "경포해변",
      location: "강원도 강릉시",
      lat: 37.8056,
      lng: 128.9089,
      count: 47,
      tags: ["해변", "일출", "가족"],
      travelPlans: ["강릉 2박3일", "동해안 여행"],
    },
    {
      name: "안목해변",
      location: "강원도 강릉시",
      lat: 37.7719,
      lng: 128.9478,
      count: 36,
      tags: ["커피", "해변", "카페"],
      travelPlans: ["강릉 카페투어", "커피거리"],
    },
    {
      name: "정동진",
      location: "강원도 강릉시",
      lat: 37.6897,
      lng: 129.0333,
      count: 29,
      tags: ["일출", "기차", "로맨틱"],
      travelPlans: ["정동진 일출", "강릉 동해"],
    },
  ];
}
