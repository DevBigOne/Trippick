package com.trippick.controller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.service.TourApiService;
import com.trippick.service.ReportService;
import com.trippick.service.UserService;
import com.trippick.service.NoticeService;
import com.trippick.service.AiItineraryService;
import com.trippick.mapper.UserMapper;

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
    private final UserService userService;
    private final UserMapper userMapper;
    private final NoticeService noticeService;
    private final ReportService reportService;
    private final AiItineraryService aiItineraryService;

    @Operation(summary = "공지사항 목록 조회", description = "관리자용 공지사항 목록을 조회합니다.")
    @GetMapping("/notices")
    public ResponseEntity<?> getAdminNotices(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(noticeService.getNotices(null, page, limit));
    }

    @Operation(summary = "공지사항 작성", description = "관리자가 새로운 공지사항을 작성합니다.")
    @PostMapping("/notices")
    public ResponseEntity<?> createNotice(@org.springframework.security.core.annotation.AuthenticationPrincipal com.trippick.model.User user, @RequestBody com.trippick.dto.request.NoticeRequest request) {
        noticeService.createNotice(user.getId(), request);
        return ResponseEntity.ok().body(Map.of("message", "공지사항이 등록되었습니다."));
    }

    @Operation(summary = "공지사항 수정", description = "기존 공지사항을 수정합니다.")
    @PutMapping("/notices/{id}")
    public ResponseEntity<?> updateNotice(@PathVariable Long id, @RequestBody com.trippick.dto.request.NoticeRequest request) {
        noticeService.updateNotice(id, request);
        return ResponseEntity.ok().body(Map.of("message", "공지사항이 수정되었습니다."));
    }

    @Operation(summary = "공지사항 삭제", description = "공지사항을 삭제합니다.")
    @DeleteMapping("/notices/{id}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return ResponseEntity.ok().body(Map.of("message", "공지사항이 삭제되었습니다."));
    }

    @Operation(summary = "사용자 관리 통계", description = "총 사용자, 활성, 정지, 휴면 사용자 수를 반환합니다.")
    @GetMapping("/users/stats")
    public ResponseEntity<?> getUserStats() {
        java.time.LocalDateTime dormantDate = java.time.LocalDateTime.now().minusYears(1);
        return ResponseEntity.ok(Map.of(
            "total", userMapper.countAll(null, null),
            "active", userMapper.countByStatus("ACTIVE"),
            "suspended", userMapper.countByStatus("SUSPENDED"),
            "dormant", userMapper.countDormant(dormantDate)
        ));
    }

    @Operation(summary = "전체 사용자 조회", description = "관리자가 전체 사용자 목록을 조회합니다.")
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        int offset = (page - 1) * limit;
        java.util.List<com.trippick.model.User> userList = userMapper.findAll(role, keyword, offset, limit);
        int totalCount = userMapper.countAll(role, keyword);
        return ResponseEntity.ok(Map.of(
            "users", userList,
            "totalCount", totalCount,
            "currentPage", page,
            "totalPages", (int) Math.ceil((double) totalCount / limit)
        ));
    }

    @Operation(summary = "사용자 상태 변경", description = "사용자의 상태를 변경합니다.")
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        userMapper.updateStatus(id, request.get("status"));
        return ResponseEntity.ok().body(Map.of("message", "사용자 상태가 변경되었습니다."));
    }

    @Operation(summary = "사용자 권한 변경", description = "사용자의 권한을 변경합니다.")
    @PatchMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> request) {
        userMapper.updateRole(id, request.get("role"));
        return ResponseEntity.ok().body(Map.of("message", "사용자 권한이 변경되었습니다."));
    }

    @Operation(summary = "사용자 닉네임 변경", description = "관리자가 사용자의 닉네임을 강제로 변경합니다.")
    @PatchMapping("/users/{id}/nickname")
    public ResponseEntity<?> updateUserNickname(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            userService.updateUserProfile(id, com.trippick.dto.UserUpdateDto.builder().nickname(request.get("nickname")).build());
            return ResponseEntity.ok().body(Map.of("message", "사용자 닉네임이 변경되었습니다."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @Operation(summary = "사용자 강제 탈퇴", description = "관리자가 사용자를 강제 탈퇴시킵니다.")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> forceDeleteUser(@PathVariable Long id) {
        userService.deleteUserAccount(id);
        return ResponseEntity.ok().body(Map.of("message", "사용자가 강제 탈퇴 처리되었습니다."));
    }

    @Operation(summary = "신고 요약 목록 조회", description = "누적 신고가 많은 사용자 순으로 요약 정보를 조회합니다.")
    @GetMapping("/reports/summary")
    public ResponseEntity<?> getReportsSummary(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            return ResponseEntity.ok(reportService.getReportsSummary(page, limit));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "신고 테이블이 없거나 데이터 오류입니다."));
        }
    }

    @Operation(summary = "공공데이터 동기화 (수동)", description = "TourAPI 관광지 데이터 DB 최신화.")
    @PostMapping("/sync/tour-api")
    public ResponseEntity<?> syncTourApi(@RequestBody Map<String, String> request) {
        String serviceKey = request.get("serviceKey");
        if (serviceKey == null || serviceKey.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Service Key가 필요합니다."));
        CompletableFuture.runAsync(() -> {
            try { tourApiService.fetchAndSaveAttractions(serviceKey); } catch (Exception e) { log.error("Error", e); }
        });
        return ResponseEntity.ok().body(Map.of("status", "started", "message", "동기화 작업이 백그라운드에서 시작되었습니다."));
    }

    @Operation(summary = "AI API 키 설정", description = "AI 서비스 사용을 위한 API 키를 동적으로 설정합니다.")
    @PostMapping("/config/ai-key")
    public ResponseEntity<?> updateAiKey(@RequestBody Map<String, String> request) {
        String apiKey = request.get("apiKey");
        if (apiKey == null || apiKey.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "API Key가 필요합니다."));
        }
        aiItineraryService.setApiKey(apiKey);
        return ResponseEntity.ok().body(Map.of("message", "AI API Key가 설정되었습니다."));
    }
}