package com.trippick.controller;

import com.trippick.dto.request.ReportRequest;
import com.trippick.model.User;
import com.trippick.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Report API", description = "커뮤니티 신고 관련 API")
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "신고 접수", description = "사용자가 부적절한 게시글이나 댓글을 신고합니다.")
    @PostMapping
    public ResponseEntity<?> submitReport(@AuthenticationPrincipal User user, @RequestBody ReportRequest request) {
        if (user == null) return ResponseEntity.status(401).body("로그인이 필요합니다.");
        
        try {
            reportService.submitReport(user.getId(), request);
            return ResponseEntity.ok().body(Map.of("message", "신고가 정상적으로 접수되었습니다."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @Operation(summary = "사용자별 신고 상세 조회", description = "관리자가 특정 사용자의 누적 신고 사유들을 확인합니다.")
    @GetMapping("/user/{reportedUserId}")
    public ResponseEntity<?> getReportDetails(@PathVariable Long reportedUserId) {
        return ResponseEntity.ok(reportService.getReportDetails(reportedUserId));
    }
}
