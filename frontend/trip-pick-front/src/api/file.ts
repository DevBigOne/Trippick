import { localAxios } from "@/utils/http-commons";

const local = localAxios();

export async function uploadImage(formData: FormData) {
  return await local.post("/files/upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
}
