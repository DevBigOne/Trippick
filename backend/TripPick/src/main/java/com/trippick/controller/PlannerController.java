package com.trippick.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.service.PlannerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Planner API", description = "여행 계획(플래너) 관련 API")
public class PlannerController {
	
	private final PlannerService plannerService;
	
	@Operation(summary = "여행 계획 저장", description = "사용자가 작성한 여행 계획(일정, 장소 포함)을 DB에 저장합니다.")
	@PostMapping
	public ResponseEntity<?> createPlan(@RequestBody TravelPlanRequest request) {
		// 테스트용 임시 사용자 ID 설정
		request.setUserId(1L);
		
		try {
			plannerService.createTravelPlan(request);
			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "여행 계획이 저장되었습니다."));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError()
					.body(Map.of("status", "error", "message", e.getMessage()));
		}
	}
}
