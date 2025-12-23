// API 기본 설정
const API_BASE_URL =
  (typeof import.meta !== "undefined" && import.meta.env?.VITE_VUE_API_URL) ||
  "http://localhost:8080";

// API 엔드포인트
export const API_ENDPOINTS = {
  // prettier-ignore
  "HOT_PLACES": "/api/hot-places",
  // prettier-ignore
  "HOT_PLACES_RANKING": "/api/hot-places/ranking",
  // prettier-ignore
  "HOT_PLACES_STATS": "/api/attractions/stats",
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
    let errorMessage = "아이디 또는 비밀번호가 올바르지 않습니다.";
    try {
      const errorData = await response.json();
      if (errorData.message) {
        errorMessage = errorData.message;
      }
    } catch (e) {
      // JSON 파싱 실패 시 기본 메시지 유지
    }
    throw new Error(errorMessage);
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
// Hot Place DTO from Backend
export interface HotPlace {
  attractionId: number;
  title: string;
  addr1: string; // address
  firstImage: string;
  latitude: number;
  longitude: number;
  visitCount: number;
  contentTypeId: number;
  rank?: number;
}

/**
 * 핫플레이스 목록 가져오기 (사용되지 않음)
 */
export async function fetchHotPlaces(): Promise<HotPlace[]> {
  return [];
}

/**
 * 핫플레이스 순위 가져오기 (Real API)
 */
export async function fetchHotPlacesRanking(limit: number = 10): Promise<HotPlace[]> {
  try {
    const response = await fetch(`${API_BASE_URL}/api/attractions/hot`);
    if (!response.ok) {
      throw new Error("Failed to fetch hot places");
    }
    const data = await response.json();
    return data.slice(0, limit).map((place: any, index: number) => ({
      ...place,
      rank: index + 1
    }));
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
    const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.HOT_PLACES_STATS}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
      },
    });

    if (!response.ok) {
      throw new Error("Failed to fetch hot places stats");
    }

    const stats: HotPlacesStats = await response.json();
    return stats;
  } catch (error) {
    console.error("Error fetching hot places stats:", error);
    return {
      totalPlans: 0,
      totalPlaces: 0,
      lastUpdated: new Date().toISOString(),
      topRegion: "-",
    };
  }
}
