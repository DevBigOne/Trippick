import { defineStore } from "pinia";
import { ref, computed } from "vue";

export interface User {
  id?: number; // 숫자 ID 추가
  username: string; // from JWT 'sub'
  nickname: string;
  email: string; // from JWT 'user_email'
  roles: string[]; // from JWT 'auth'
  profileImage?: string;
  planCount?: number;
  totalLikes?: number;
  totalForks?: number;
  totalTravelDays?: number;
}

// A simple JWT decoder without external libraries
function decodeJwt(token: string): any {
  try {
    const parts = token.split(".");
    if (parts.length < 2) return null; // 유효하지 않은 토큰 형식 처리

    const base64Url = parts[1];
    if (!base64Url) return null; // TypeScript 에러 방지용 명시적 체크

    const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split("")
        .map(function (c) {
          return "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2);
        })
        .join("")
    );

    return JSON.parse(jsonPayload);
  } catch (e) {
    console.error("Failed to decode JWT", e);
    return null;
  }
}

export const useUserStore = defineStore("user", () => {
  const currentUser = ref<User | null>(null);
  const token = ref<string | null>(localStorage.getItem("trippick_token"));

  const isLoggedIn = computed(() => !!currentUser.value);

  const setToken = (newToken: string | null) => {
    token.value = newToken;
    if (newToken) {
      localStorage.setItem("trippick_token", newToken);
    } else {
      localStorage.removeItem("trippick_token");
    }
  };

  const login = (accessToken: string) => {
    setToken(accessToken);
    const payload = decodeJwt(accessToken);
    if (payload) {
      currentUser.value = {
        username: payload.sub,
        nickname: payload.nickname || payload.sub,
        email: payload.user_email, // JWT에서 'user_email' 클레임 정보 가져오기
        roles: payload.auth ? payload.auth.split(",") : [],
        profileImage: payload.profile_image || "",
      };
    }
  };

  const logout = () => {
    currentUser.value = null;
    setToken(null);
  };

  const checkAuth = () => {
    const savedToken = localStorage.getItem("trippick_token");
    if (savedToken) {
      const payload = decodeJwt(savedToken);
      if (payload && payload.exp * 1000 > Date.now()) {
        login(savedToken);
      } else {
        // Token is expired or invalid
        logout();
      }
    }
  };

   const fetchUser = async () => {
        if (!token.value) return;
   
        try {
          // API_ENDPOINTS.UPDATE_MY_PROFILE와 같은 엔드포인트 사용 (/api/users/me)
          const response = await fetch("/api/users/me", {
            headers: {
              Authorization: `Bearer ${token.value}`,
            },
          });
   
          if (response.ok) {
            const userData = await response.json();
            // 받아온 정보로 currentUser 갱신
            currentUser.value = {
              id: userData.id, // 추가
              username: userData.username, // UserDto 필드명 확인 필요 (보통 username)
              nickname: userData.nickname,
              email: userData.email,
              roles: [], // 백엔드 응답에 roles가 없다면 빈 배열 또는 기존 값 유지
              profileImage: userData.profileImage, // 백엔드에서 보내주는 필드명
              planCount: userData.planCount,
              totalLikes: userData.totalLikes,
              totalForks: userData.totalForks,
              totalTravelDays: userData.totalTravelDays,
            };
          }
        } catch (error) {
          console.error("Failed to fetch user info:", error);
        }
      };

  // Check auth status on store initialization
  checkAuth();

  return {
    currentUser,
    token,
    isLoggedIn,
    login,
    logout,
    checkAuth,
    fetchUser,
  };
});


