package com.trippick.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.service.TourApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tour")
@RequiredArgsConstructor
@Tag(name = "Tour Data Sync API", description = "공공데이터 동기화 관리 API")
public class TourApiController {
	
	private final TourApiService tourApiService;
	
	@Operation(summary = "관광지 데이터 수동 동기화", description = "공공데이터포털에서 최신 관광지 정보를 가져와 DB를 업데이트합니다.")
	@PostMapping("/sync")
	public ResponseEntity<String> syncAttractions() {
		tourApiService.fetchAndSaveAttractions();
		return ResponseEntity.ok("공공데이터 동기화 작업이 실행되었습니다. 로그를 확인해주세요.");
	}
}
