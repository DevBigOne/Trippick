import { localAxios } from "../utils/http-commons";

const local = localAxios();

// 시도 목록 조회
function listSidos() {
  return local.get("/attractions/sidos");
}

// 구군 목록 조회
function listGuguns(sidoCode: number) {
  return local.get(`/attractions/${sidoCode}/guguns`);
}

// 관광지 타입 목록 조회
function listContentTypes() {
  return local.get("/attractions/content-types");
}

// 관광지 검색 API 호출
function listAttractions(param: any) {
  return local.get("/attractions", { params: param });
}

// 인기 명소 Top 10 조회 (Hot Places)
function getHotPlaces() {
  return local.get("/attractions/hot");
}

export { listSidos, listGuguns, listContentTypes, listAttractions, getHotPlaces };
