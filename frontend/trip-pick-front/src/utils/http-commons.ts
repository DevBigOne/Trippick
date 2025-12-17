import axios from "axios";

const { VITE_VUE_API_URL } = import.meta.env;

function localAxios() {
  const instance = axios.create({
    baseURL: VITE_VUE_API_URL || "http://localhost:8080/api",
    headers: {
      "Content-Type": "application/json;charset=utf-8",
    },
  });

  // Request Interceptor: 요청 전에 토큰을 헤더에 추가
  instance.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem("trippick_token");
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    (error) => {
      return Promise.reject(error);
    }
  );

  return instance;
}

export { localAxios };
