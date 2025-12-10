package com.trippick.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.trippick.dto.request.AttractionSearchRequest;
import com.trippick.dto.response.AttractionResponse;
import com.trippick.dto.response.TourApiResponse;

@Mapper
public interface AttractionMapper {
	// 검색 조건에 맞는 관광지 목록 조회
	List<AttractionResponse> searchAttractions(AttractionSearchRequest request);
	
	// 공공데이터 Upsert
	void upsertAttraction(TourApiResponse.Item item);
}
