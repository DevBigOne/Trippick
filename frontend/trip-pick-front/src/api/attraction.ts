import { localAxios } from "../utils/http-commons";

const local = localAxios();

// 검색 파라미터 타입 정의
interface SearchParams {
  sidoCode?: number; // 시도 코드
  gugunCode?: number; // 구군 코드
  contentTypeId?: number; // 관광지 타입
  keyword?: string; // 검색어
}

// 관광지 검색 API 호출
function listAttractions(
  param: SearchParams,
  success: (response: any) => void,
  fail: (error: any) => void
) {
  local.get("/attractions", { params: param }).then(success).catch(fail);
}

export { listAttractions };
