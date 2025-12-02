import { defineStore } from "pinia";
import { ref } from "vue";

export interface User {
  username: string;
  email: string;
}

export const useUserStore = defineStore("user", () => {
  const currentUser = ref<User | null>(null);

  const login = (user: User) => {
    currentUser.value = user;
    localStorage.setItem("trippick_current_user", JSON.stringify(user));
  };

  const logout = () => {
    currentUser.value = null;
    localStorage.removeItem("trippick_current_user");
  };

  const checkAuth = () => {
    const user = localStorage.getItem("trippick_current_user");
    if (user) {
      try {
        currentUser.value = JSON.parse(user);
      } catch (e) {
        console.error("Failed to parse user from local storage", e);
        localStorage.removeItem("trippick_current_user");
      }
    }
  };

  return {
    currentUser,
    login,
    logout,
    checkAuth,
  };
});
