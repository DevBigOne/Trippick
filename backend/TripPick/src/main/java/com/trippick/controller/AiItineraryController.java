package com.trippick.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.dto.request.AiItineraryRequest;
import com.trippick.dto.response.AiItineraryResponse;
import com.trippick.service.AiItineraryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Itinerary API", description = "AI 기반 여행 계획 생성 관련 API")
public class AiItineraryController {

    private final AiItineraryService aiItineraryService;

    @Operation(summary = "AI 맞춤형 여행 코스 생성", description = "사용자의 입력(여행지, 기간, 스타일 등)을 바탕으로 AI가 여행 코스를 자동 생성합니다.")
    @PostMapping("/itinerary")
    public ResponseEntity<AiItineraryResponse> createItinerary(@RequestBody AiItineraryRequest request) {
        log.info("AI 여행 계획 생성 요청: {}", request);
        AiItineraryResponse response = aiItineraryService.generateItinerary(request);
        return ResponseEntity.ok(response);
    }
}
