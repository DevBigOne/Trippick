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
            PlanComment comment = PlanComment.builder()
                    .planId(planId)
                    .userId(userId)
                    .content(request.getContent())
                    .parentId(request.getParentId())
                    .build();

            commentMapper.insertComment(comment);

            // 알림 처리
            TravelPlan plan = plannerMapper.findById(planId);
            if (plan == null) return;

            if (request.getParentId() == null) {
                // 일반 댓글: 계획 소유자에게 알림 (본인이 단 경우 제외)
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
                // 대댓글: 부모 댓글 작성자에게 알림 (본인이 단 경우 제외)
                commentMapper.findById(request.getParentId()).ifPresent(parentComment -> {
                    if (!parentComment.getUserId().equals(userId)) {
                        notificationService.sendNotification(
                            parentComment.getUserId(), 
                            userId, 
                            "REPLY", 
                            "내 댓글에 새로운 답글이 달렸습니다.", 
                            "/plans/" + planId, 
                            planId
                        );
                    }
                });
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
                            "내 댓글에 좋아요가 달렸습니다.", 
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
