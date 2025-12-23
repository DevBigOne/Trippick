package com.trippick.controller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.service.TourApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin API", description = "관리자 전용 API")
public class AdminController {

    private final TourApiService tourApiService;

    @Operation(summary = "공공데이터 동기화 (수동)", description = "TourAPI로부터 관광지 데이터를 가져와 DB를 최신화합니다. 작업은 비동기로 진행됩니다.")
    @PostMapping("/sync/tour-api")
    public ResponseEntity<?> syncTourApi(@org.springframework.web.bind.annotation.RequestBody Map<String, String> request) {
        String serviceKey = request.get("serviceKey");
        
        if (serviceKey == null || serviceKey.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Service Key가 필요합니다."));
        }

        log.info("관리자 요청에 의한 공공데이터 동기화 시작 (Key: {}***)", serviceKey.substring(0, Math.min(serviceKey.length(), 5)));
        
        // 비동기 실행
        CompletableFuture.runAsync(() -> {
            try {
                tourApiService.fetchAndSaveAttractions(serviceKey);
                log.info("공공데이터 동기화 작업 완료");
            } catch (Exception e) {
                log.error("공공데이터 동기화 중 오류 발생", e);
            }
        });

        return ResponseEntity.ok()
                .body(Map.of("status", "started", "message", "공공데이터 동기화 작업이 백그라운드에서 시작되었습니다."));
    }
}
