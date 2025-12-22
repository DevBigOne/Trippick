package com.trippick.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.request.AttractionSearchRequest;
import com.trippick.dto.response.AttractionResponse;
import com.trippick.dto.response.ContentTypeResponse;
import com.trippick.dto.response.GugunResponse;
import com.trippick.dto.response.SidoResponse;
import com.trippick.mapper.AttractionMapper;
import com.trippick.dto.response.HotPlaceResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttractionService {
	private final AttractionMapper attractionMapper;

	public List<AttractionResponse> searchAttractions(AttractionSearchRequest request) {
		validateRequest(request);
		return attractionMapper.searchAttractions(request);
	}

	public List<HotPlaceResponse> getHotPlaces() {
		return attractionMapper.selectHotPlaces();
	}

	public com.trippick.dto.response.AttractionStatsResponse getStats() {
		return com.trippick.dto.response.AttractionStatsResponse.builder()
				.totalPlans(attractionMapper.selectTotalPlansCount())
				.totalPlaces(attractionMapper.selectTotalPlanPlacesCount())
				.topRegion(attractionMapper.selectTopRegion())
				.lastUpdated(java.time.LocalDateTime.now())
				.build();
	}

	// 유효성 검사
	private void validateRequest(AttractionSearchRequest request) {
		String keyword = request.getKeyword();
		// 검색어가 있는데 2글자 미만이면 에러
		if (keyword != null && !keyword.isBlank() && keyword.length() < 2) {
			throw new IllegalArgumentException("검색어는 최소 2글자 이상이어야 합니다");
		}
		// 시도 코드 없이 구군 코드만 왔을 때 에러
		if (request.getSidoCode() == null && request.getGugunCode() != null) {
			throw new IllegalArgumentException("구군 코드는 시도 코드와 함께 선택해야 합니다.");
		}
	}

	public List<SidoResponse> getSidos() {
		return attractionMapper.selectSidos();
	}

	public List<GugunResponse> getGuguns(int sidoCode) {
		return attractionMapper.selectGuguns(sidoCode);
	}

	public List<ContentTypeResponse> getContentTypes() {
		return attractionMapper.selectContentTypes();
	}
}
