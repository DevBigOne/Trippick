import { localAxios } from "@/utils/http-commons";

const axios = localAxios();

export const syncTourApi = async (serviceKey: string) => {
  const response = await axios.post("/admin/sync/tour-api", { serviceKey });
  return response.data;
};

export const fetchAllUsers = async (params: { role?: string; keyword?: string; page?: number; limit?: number }) => {
  const response = await axios.get("/admin/users", { params });
  return response.data;
};

export const fetchUserStats = async () => {
  const response = await axios.get("/admin/users/stats");
  return response.data;
};

// --- Notice Management ---
export const createNotice = async (noticeData: any) => {
  const response = await axios.post("/admin/notices", noticeData);
  return response.data;
};

export const updateNotice = async (id: number, noticeData: any) => {
  const response = await axios.put(`/admin/notices/${id}`, noticeData);
  return response.data;
};

export const deleteNotice = async (id: number) => {
  const response = await axios.delete(`/admin/notices/${id}`);
  return response.data;
};

export const updateUserStatus = async (id: number, status: string) => {
  const response = await axios.patch(`/admin/users/${id}/status`, { status });
  return response.data;
};

export const updateUserRole = async (id: number, role: string) => {
  const response = await axios.patch(`/admin/users/${id}/role`, { role });
  return response.data;
};

export const updateUserNickname = async (id: number, nickname: string) => {
  const response = await axios.patch(`/admin/users/${id}/nickname`, { nickname });
  return response.data;
};
