package com.trippick.controller;

import com.trippick.dto.request.PlanCommentRequest;
import com.trippick.dto.response.PlanCommentResponse;
import com.trippick.model.User;
import com.trippick.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Comment API", description = "여행 계획 댓글 관련 API")
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "댓글 작성")
    @PostMapping("/{planId}/comments")
    public ResponseEntity<?> createComment(
            @PathVariable Long planId,
            @AuthenticationPrincipal User user,
            @RequestBody PlanCommentRequest request) {
        commentService.createComment(planId, user.getId(), request);
        return ResponseEntity.ok(Map.of("message", "댓글이 작성되었습니다."));
    }

    @Operation(summary = "댓글 목록 조회")
    @GetMapping("/{planId}/comments")
    public ResponseEntity<List<PlanCommentResponse>> getComments(
            @PathVariable Long planId,
            @AuthenticationPrincipal User user) {
        Long userId = (user != null) ? user.getId() : 0L;
        return ResponseEntity.ok(commentService.getComments(planId, userId));
    }

    @Operation(summary = "댓글 삭제")
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal User user) {
        commentService.deleteComment(commentId, user.getId());
        return ResponseEntity.ok(Map.of("message", "댓글이 삭제되었습니다."));
    }

    @Operation(summary = "댓글 좋아요 토글")
    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<?> toggleLike(
            @PathVariable Long commentId,
            @AuthenticationPrincipal User user) {
        commentService.toggleCommentLike(commentId, user.getId());
        return ResponseEntity.ok(Map.of("message", "좋아요 상태가 변경되었습니다."));
    }
}
