// API 기본 설정
// const API_BASE_URL =
//   (typeof import.meta !== "undefined" && import.meta.env?.VITE_API_BASE_URL) ||
//   "https://api.trippick.com";

// API 엔드포인트
export const API_ENDPOINTS = {
  // prettier-ignore
  "HOT_PLACES": "/api/hot-places",
  // prettier-ignore
  "HOT_PLACES_RANKING": "/api/hot-places/ranking",
  // prettier-ignore
  "HOT_PLACES_STATS": "/api/hot-places/stats",
  // prettier-ignore
  "SIGNUP": "/api/auth/signup",
  // prettier-ignore
  "LOGIN": "/api/auth/login",
  // prettier-ignore
  "FIND_ID_SEND_CODE": "/api/auth/find-id/send-code",
  // prettier-ignore
  "FIND_ID_VERIFY": "/api/auth/find-id/verify",
  // prettier-ignore
  "RESET_PASSWORD": "/api/auth/reset-password",
  // prettier-ignore
  "SEND_VERIFICATION_CODE": "/api/auth/send-verification-code",
  // prettier-ignore
  "VERIFY_EMAIL": "/api/auth/verify-email",
  // prettier-ignore
  "CHECK_USERNAME": "/api/auth/check-username",
  // prettier-ignore
  "CHECK_NICKNAME": "/api/auth/check-nickname",
  // prettier-ignore
  "UPDATE_MY_PROFILE": "/api/users/me",
  // prettier-ignore
  "CHANGE_MY_PASSWORD": "/api/users/me/password",
  //파일 업로드 추가
  FILE_UPLOAD: "/api/files/upload",
};

// =======================================================================================
// 데이터 타입
// =======================================================================================

// 사용자 인증 관련 타입
export interface UserSignUpDto {
  username: string;
  email: string;
  password: string;
  nickname: string;
}

export interface UserLoginDto {
  username: string;
  password: string;
}

export interface ChangePasswordDto {
  currentPassword: string;
  newPassword: string;
}

export interface JwtAuthenticationResponse {
  accessToken: string;
  tokenType: string;
}

export interface FindIdRequestDto {
  email: string;
}

export interface FindIdResponseDto {
  username: string;
}

export interface ResetPasswordRequestDto {
  username: string;
  email: string;
}

export interface EmailVerificationRequestDto {
  email: string;
  code: string;
}

// 프로필 업데이트 관련 타입
export interface UserUpdateDto {
  nickname?: string;
  profileImage?: string;
}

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

// =======================================================================================
// API 함수
// =======================================================================================
import { useUserStore } from "@/stores/user";

/**
 * 회원가입
 */
export async function signupUser(userData: UserSignUpDto) {
  const response = await fetch(API_ENDPOINTS.SIGNUP, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(userData),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "회원가입에 실패했습니다.");
  }

  return response.text(); // "회원가입 성공적으로 완료되었습니다." 메시지 반환
}

/**
 * 로그인
 */
export async function loginUser(
  loginData: UserLoginDto
): Promise<JwtAuthenticationResponse> {
  const response = await fetch(API_ENDPOINTS.LOGIN, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(loginData),
  });

  if (!response.ok) {
    // 401 Unauthorized 와 같은 에러를 포함하여 처리
    throw new Error("아이디 또는 비밀번호가 올바르지 않습니다.");
  }

  return response.json();
}

/**
 * 내 프로필 정보 업데이트
 */
export async function updateMyProfile(
  profileData: UserUpdateDto
): Promise<string> {
  const userStore = useUserStore();
  const token = userStore.token;

  if (!token) {
    throw new Error("인증 토큰이 없습니다. 로그인이 필요합니다.");
  }

  const response = await fetch(API_ENDPOINTS.UPDATE_MY_PROFILE, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(profileData),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "프로필 업데이트에 실패했습니다.");
  }

  return response.text();
}

/**
 * 내 비밀번호 변경
 */
export async function changeMyPassword(
  passwordData: ChangePasswordDto
): Promise<string> {
  const userStore = useUserStore();
  const token = userStore.token;

  if (!token) {
    throw new Error("인증 토큰이 없습니다. 로그인이 필요합니다.");
  }

  const response = await fetch(API_ENDPOINTS.CHANGE_MY_PASSWORD, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(passwordData),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "비밀번호 변경에 실패했습니다.");
  }

  return response.text();
}

/**
 * 회원 탈퇴
 */
export async function deleteMyAccount(): Promise<string> {
  const userStore = useUserStore();
  const token = userStore.token;

  if (!token) {
    throw new Error("인증 토큰이 없습니다. 로그인이 필요합니다.");
  }

  const response = await fetch(API_ENDPOINTS.UPDATE_MY_PROFILE, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "회원 탈퇴에 실패했습니다.");
  }

  return response.text();
}

/**
 * 파일 업로드
 */
export async function uploadFile(file: File): Promise<string> {
  const userStore = useUserStore();
  const token = userStore.token;

  if (!token) {
    throw new Error("인증 토큰이 없습니다. 로그인이 필요합니다.");
  }

  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch(API_ENDPOINTS.FILE_UPLOAD, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      // FormData를 보낼 때는 브라우저가 자동으로 boundary를 포함한
      // multipart/form-data 헤더를 설정하므로 Content-Type을 명시하지 않습니다.
    },
    body: formData,
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "파일 업로드에 실패했습니다.");
  }

  const result = await response.json();
  return result.url;
}
/**
 * 아이디 찾기용 인증 코드 발송
 */
export async function sendVerificationCodeForFindId(email: string): Promise<string> {
  const response = await fetch(API_ENDPOINTS.FIND_ID_SEND_CODE, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ email }),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "인증 코드 발송에 실패했습니다.");
  }

  return response.text();
}

/**
 * 아이디 찾기용 이메일 인증 및 아이디 반환
 */
export async function verifyCodeAndFindId(
  verificationData: EmailVerificationRequestDto
): Promise<FindIdResponseDto> {
  const response = await fetch(API_ENDPOINTS.FIND_ID_VERIFY, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(verificationData),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "인증에 실패했습니다.");
  }

  return response.json();
}

/**
 * 비밀번호 재설정 요청
 */
export async function resetPassword(
  resetData: ResetPasswordRequestDto
): Promise<string> {
  const response = await fetch(API_ENDPOINTS.RESET_PASSWORD, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(resetData),
  });

  if (!response.ok) {
    throw new Error("입력하신 정보와 일치하는 계정을 찾을 수 없습니다.");
  }

  return response.text();
}

/**
 * 이메일 인증 코드 발송
 */
export async function sendVerificationCode(email: string): Promise<string> {
  const response = await fetch(API_ENDPOINTS.SEND_VERIFICATION_CODE, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ email }),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "인증 코드 발송에 실패했습니다.");
  }

  return response.text();
}

/**
 * 이메일 인증 코드 확인
 */
export async function verifyEmail(
  verificationData: EmailVerificationRequestDto
): Promise<string> {
  const response = await fetch(API_ENDPOINTS.VERIFY_EMAIL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(verificationData),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "이메일 인증에 실패했습니다.");
  }

  return response.text();
}

/**
 * 아이디(username) 중복 확인
 */
export async function checkUsernameAvailability(
  username: string
): Promise<Response> {
  const response = await fetch(
    `${API_ENDPOINTS.CHECK_USERNAME}?username=${username}`
  );
  return response;
}

/**
 * 닉네임(nickname) 중복 확인
 */
export async function checkNicknameAvailability(
  nickname: string
): Promise<Response> {
  const response = await fetch(
    `${API_ENDPOINTS.CHECK_NICKNAME}?nickname=${nickname}`
  );
  return response;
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
