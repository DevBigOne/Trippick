import { defineStore } from "pinia";
import { ref, computed } from "vue";

export interface User {
  id?: number;
  username: string;
  nickname: string;
  email: string;
  role: string; // roles: string[]에서 role: string으로 변경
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
  const isAdmin = computed(() => currentUser.value?.role === 'ROLE_ADMIN');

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
        email: payload.user_email,
        role: payload.role || 'ROLE_USER', // 'auth' 대신 'role' 사용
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

  const initializeAuth = async () => {
    checkAuth();
    if (isLoggedIn.value) {
      await fetchUser();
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
              id: userData.id,
              username: userData.username,
              nickname: userData.nickname,
              email: userData.email,
              role: userData.role || 'ROLE_USER', // roles: [] 대신 role 사용
              profileImage: userData.profileImage,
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
    isAdmin,
    login,
    logout,
    checkAuth,
    initializeAuth,
    fetchUser,
  };
});


