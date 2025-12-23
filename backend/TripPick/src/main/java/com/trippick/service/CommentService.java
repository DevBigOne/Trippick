package com.trippick.service;

import com.trippick.dto.request.PlanCommentRequest;
import com.trippick.dto.response.PlanCommentResponse;
import com.trippick.mapper.CommentMapper;
import com.trippick.mapper.PlannerMapper;
import com.trippick.model.PlanComment;
import com.trippick.model.TravelPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final PlannerMapper plannerMapper;
    private final NotificationService notificationService;

    @Transactional
    public void createComment(Long planId, Long userId, PlanCommentRequest request) {
        try {
            Long parentId = request.getParentId();
            Long notificationReceiverId = null; // 알림 받을 사람 ID

            if (parentId != null) {
                // 부모 댓글 조회
                PlanComment parent = commentMapper.findById(parentId)
                        .orElseThrow(() -> new IllegalArgumentException("삭제된 댓글에는 답글을 달 수 없습니다."));

                // 1. 대댓글의 대댓글인 경우 (Depth 제한: 최대 2단계)
                // 부모가 이미 대댓글(parentId가 있음)이라면, 최상위 부모를 parentId로 설정
                if (parent.getParentId() != null) {
                    parentId = parent.getParentId();
                    // 알림은 '내가 답글을 달려고 했던 그 사람(중간 댓글 작성자)'에게 가야 함
                    notificationReceiverId = parent.getUserId();
                } else {
                    // 일반 대댓글인 경우, 부모 댓글 작성자에게 알림
                    notificationReceiverId = parent.getUserId();
                }
            }

            PlanComment comment = PlanComment.builder()
                    .planId(planId)
                    .userId(userId)
                    .content(request.getContent())
                    .parentId(parentId)
                    .build();

            commentMapper.insertComment(comment);

            // 2. 알림 전송 로직
            TravelPlan plan = plannerMapper.findById(planId);
            if (plan == null) return;

            if (comment.getParentId() == null) {
                // Case A: 일반 댓글 -> 계획 소유자에게 알림 (본인 제외)
                if (!plan.getUserId().equals(userId)) {
                    notificationService.sendNotification(
                        plan.getUserId(), 
                        userId, 
                        "COMMENT", 
                        "'" + plan.getTitle() + "' 계획에 새로운 댓글이 달렸습니다.", 
                        "/plans/" + planId, 
                        planId
                    );
                }
            } else {
                // Case B: 답글 -> 원댓글 작성자(혹은 언급된 대상)에게 알림 (본인 제외)
                if (notificationReceiverId != null && !notificationReceiverId.equals(userId)) {
                    notificationService.sendNotification(
                        notificationReceiverId, 
                        userId, 
                        "REPLY", 
                        "내 댓글에 새로운 답글이 달렸습니다.", 
                        "/plans/" + planId, 
                        planId
                    );
                }
                
                // 또한, 계획 소유자가 답글 작성자도 아니고, 원댓글 작성자도 아닐 경우 알림
                if (!plan.getUserId().equals(userId) && !plan.getUserId().equals(notificationReceiverId)) {
                    notificationService.sendNotification(
                        plan.getUserId(),
                        userId,
                        "REPLY",
                        "'" + plan.getTitle() + "' 계획에 새로운 답글이 달렸습니다.",
                        "/plans/" + planId,
                        planId
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("댓글 작성 실패", e);
        }
    }

    public List<PlanCommentResponse> getComments(Long planId, Long userId) {
        try {
            return commentMapper.findCommentsByPlanId(planId, userId);
        } catch (SQLException e) {
            throw new RuntimeException("댓글 조회 실패", e);
        }
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        try {
            commentMapper.findById(commentId).ifPresent(comment -> {
                if (comment.getUserId().equals(userId)) {
                    try {
                        commentMapper.deleteComment(commentId);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    throw new SecurityException("댓글 삭제 권한이 없습니다.");
                }
            });
        } catch (SQLException e) {
            throw new RuntimeException("댓글 삭제 실패", e);
        }
    }

    @Transactional
    public void toggleCommentLike(Long commentId, Long userId) {
        try {
            int count = commentMapper.checkLike(commentId, userId);
            if (count > 0) {
                commentMapper.deleteLike(commentId, userId);
            } else {
                commentMapper.insertLike(commentId, userId);
                
                // 알림 처리: 댓글 작성자에게 알림 (본인 제외)
                commentMapper.findById(commentId).ifPresent(comment -> {
                    if (!comment.getUserId().equals(userId)) {
                        notificationService.sendNotification(
                            comment.getUserId(), 
                            userId, 
                            "LIKE", 
                            "회원님의 댓글을 좋아합니다.", 
                            "/plans/" + comment.getPlanId(), 
                            comment.getPlanId()
                        );
                    }
                });
            }
        } catch (SQLException e) {
            throw new RuntimeException("댓글 좋아요 처리 실패", e);
        }
    }
}