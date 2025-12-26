package com.trippick.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.dto.request.AttractionSearchRequest;
import com.trippick.dto.response.AttractionResponse;
import com.trippick.dto.response.ContentTypeResponse;
import com.trippick.dto.response.GugunResponse;
import com.trippick.dto.response.SidoResponse;
import com.trippick.dto.response.TourApiResponse;
import com.trippick.dto.response.HotPlaceResponse;

@Mapper
public interface AttractionMapper {
	// 검색 조건에 맞는 관광지 목록 조회
	List<AttractionResponse> searchAttractions(AttractionSearchRequest request);

	// AI 생성을 위한 장소명 기반 검색 (유사도 검색)
	List<AttractionResponse> searchAttractionsByName(@Param("keyword") String keyword);

	// 인기 명소(Hot Places) Top 10 조회
	List<HotPlaceResponse> selectHotPlaces();

	// 공공데이터 Upsert
	void upsertAttraction(TourApiResponse.Item item);

	// AI 생성 장소 추가 등록 (Auto Increment ID 반환)
	void insertAiAttraction(@Param("params") java.util.Map<String, Object> params);

	// 통계 관련
	long selectTotalPlansCount();

	long selectTotalPlanPlacesCount();

	String selectTopRegion();

	// 시도 정보 저장
	void upsertSido(TourApiResponse.Item item);

	// 구군 정보 저장
	void upsertGugun(@Param("sidoCode") Integer sidoCode, TourApiResponse.Item item);

	// 콘텐츠 타입 정보 저장
	void upsertContentType(TourApiResponse.Item item);

	// 시도 정보 조회
	List<SidoResponse> selectSidos();

	// 구군 정보 조회
	List<GugunResponse> selectGuguns(int sidoCode);

	// 콘텐츠 타입 목록 조회
	List<ContentTypeResponse> selectContentTypes();
}
