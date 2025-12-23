import { localAxios } from "../utils/http-commons";

const local = localAxios();

// 내 알림 목록 조회
export const getNotifications = (page = 1, size = 4) => {
  return local.get(`/notifications?page=${page}&size=${size}`);
};

// 미확인 알림 수 조회
export const getUnreadCount = () => {
  return local.get("/notifications/unread-count");
};

// 알림 읽음 처리
export const markAsRead = (id: number) => {
  return local.put(`/notifications/${id}/read`);
};

// 모든 알림 읽음 처리
export const markAllAsRead = () => {
  return local.put("/notifications/read-all");
};
