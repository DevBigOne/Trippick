package com.trippick.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.trippick.service.NoticeService;
import com.trippick.model.Notice;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
@Tag(name = "Notice API", description = "공지사항 조회 API")
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "공지사항 목록 조회", description = "공지사항 목록을 조회합니다. 검색 및 페이징을 지원합니다.")
    @GetMapping
    public ResponseEntity<?> getNotices(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(noticeService.getNotices(keyword, page, limit));
    }

    @Operation(summary = "상단 고정 공지 조회", description = "isPinned가 TRUE인 공지사항 목록을 가져옵니다.")
    @GetMapping("/pinned")
    public ResponseEntity<List<Notice>> getPinnedNotices() {
        return ResponseEntity.ok(noticeService.getPinnedNotices());
    }

    @Operation(summary = "공지사항 상세 조회", description = "ID로 공지사항의 상세 내용을 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<com.trippick.model.Notice> getNoticeDetail(@PathVariable Long id, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        com.trippick.model.Notice notice = noticeService.getNoticeDetail(id, request, response);
        return notice != null ? ResponseEntity.ok(notice) : ResponseEntity.notFound().build();
    }
}
