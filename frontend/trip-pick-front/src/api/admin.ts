import { localAxios } from "@/utils/http-commons";

const axios = localAxios();

export const syncTourApi = async (serviceKey: string) => {
  const response = await axios.post("/admin/sync/tour-api", { serviceKey });
  return response.data;
};
