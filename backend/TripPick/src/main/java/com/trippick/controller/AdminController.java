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
    private final com.trippick.service.UserService userService;
    private final com.trippick.mapper.UserMapper userMapper;
    private final com.trippick.service.NoticeService noticeService;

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

    @Operation(summary = "전체 사용자 조회", description = "관리자가 전체 사용자 목록을 조회합니다. 필터, 검색, 페이징을 지원합니다.")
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

    @Operation(summary = "사용자 상태 변경", description = "사용자의 상태(ACTIVE, SUSPENDED 등)를 변경합니다.")
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        userMapper.updateStatus(id, status);
        return ResponseEntity.ok().body(Map.of("message", "사용자 상태가 변경되었습니다."));
    }

    @Operation(summary = "사용자 권한 변경", description = "사용자의 권한(ROLE_USER, ROLE_ADMIN)을 변경합니다.")
    @PatchMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String role = request.get("role");
        userMapper.updateRole(id, role);
        return ResponseEntity.ok().body(Map.of("message", "사용자 권한이 변경되었습니다."));
    }

    @Operation(summary = "공공데이터 동기화 (수동)", description = "TourAPI로부터 관광지 데이터를 가져와 DB를 최신화합니다. 작업은 비동기로 진행됩니다.")
    @PostMapping("/sync/tour-api")
    public ResponseEntity<?> syncTourApi(@RequestBody Map<String, String> request) {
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
