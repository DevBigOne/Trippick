package com.trippick.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.dto.request.AttractionSearchRequest;
import com.trippick.dto.response.AttractionResponse;
import com.trippick.dto.response.AttractionStatsResponse;
import com.trippick.dto.response.ContentTypeResponse;
import com.trippick.dto.response.GugunResponse;
import com.trippick.dto.response.SidoResponse;
import com.trippick.service.AttractionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.trippick.dto.response.HotPlaceResponse; // Add import

@Slf4j
@RestController
@RequestMapping("/api/attractions")
@RequiredArgsConstructor
@Tag(name = "Attraction API", description = "관광지 검색 및 조회 API")
public class AttractionController {

	private final AttractionService attractionService;

	@Operation(summary = "인기 명소 Top 10 조회", description = "여행 계획에 가장 많이 포함된 관광지 10곳을 조회합니다.")
	@GetMapping("/hot")
	public ResponseEntity<List<HotPlaceResponse>> getHotPlaces() {
		return ResponseEntity.ok(attractionService.getHotPlaces());
	}

	@Operation(summary = "서비스 실시간 통계 조회", description = "총 여행 계획 수, 등록된 장소 수, 인기 지역을 조회합니다.")
	@GetMapping("/stats")
	public ResponseEntity<AttractionStatsResponse> getStats() {
		return ResponseEntity.ok(attractionService.getStats());
	}

	@Operation(summary = "관광지 검색", description = "시도, 구군, 타입, 키워드를 기준으로 관광지를 검색합니다.")
	@GetMapping
	public ResponseEntity<Map<String, Object>> searchAttractions(
			@ParameterObject @ModelAttribute AttractionSearchRequest request) {
		log.info("Search Request: {}", request);

		List<AttractionResponse> list = attractionService.searchAttractions(request);
		Map<String, Object> response = new HashMap<>();

		response.put("status", "success");
		response.put("data", list);
		response.put("count", list.size());

		return ResponseEntity.ok(response);
	}

	@Operation(summary = "시도 목록 조회", description = "전국 시도 목록을 반환합니다.")
	@GetMapping("/sidos")
	public ResponseEntity<List<SidoResponse>> getSidos() {
		return ResponseEntity.ok(attractionService.getSidos());
	}

	@Operation(summary = "구군 목록 조회", description = "선택한 시도의 구군 목록을 반환합니다.")
	@GetMapping("/{sidoCode}/guguns")
	public ResponseEntity<List<GugunResponse>> getGuguns(
			@Parameter(description = "시도 코드", required = true) @PathVariable("sidoCode") int sidoCode) {
		return ResponseEntity.ok(attractionService.getGuguns(sidoCode));
	}

	@Operation(summary = "관광지 타입 목록 조회", description = "관광지 타입 목록을 반환합니다.")
	@GetMapping("/content-types")
	public ResponseEntity<List<ContentTypeResponse>> getContentTypes() {
		return ResponseEntity.ok(attractionService.getContentTypes());
	}
}
