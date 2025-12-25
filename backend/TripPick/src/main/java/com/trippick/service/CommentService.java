package com.trippick.service;

import com.trippick.dto.request.PlanCommentRequest;
import com.trippick.dto.response.PlanCommentResponse;
import com.trippick.mapper.CommentMapper;
import com.trippick.mapper.PlanMemberMapper;
import com.trippick.mapper.PlannerMapper;
import com.trippick.model.PlanComment;
import com.trippick.model.PlanMember;
import com.trippick.model.TravelPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final PlannerMapper plannerMapper;
    private final PlanMemberMapper planMemberMapper;
    private final NotificationService notificationService;

    @Transactional
    public void createComment(Long planId, Long userId, PlanCommentRequest request) {
        try {
            Long parentId = request.getParentId();
            Long targetReceiverId = null; // 대댓글일 경우 원댓글 작성자 저장용

            if (parentId != null) {
                PlanComment parent = commentMapper.findById(parentId)
                        .orElseThrow(() -> new IllegalArgumentException("삭제된 댓글에는 답글을 달 수 없습니다."));
                
                targetReceiverId = parent.getUserId(); // 원댓글 작성자 ID

                if (parent.getParentId() != null) {
                    parentId = parent.getParentId(); // 2단계 depth 유지
                }
            }

            PlanComment comment = PlanComment.builder()
                    .planId(planId)
                    .userId(userId)
                    .content(request.getContent())
                    .parentId(parentId)
                    .build();

            commentMapper.insertComment(comment);

            // [알림 전송 로직]
            TravelPlan plan = plannerMapper.findById(planId);
            if (plan == null) return;

            // 중복 발송 방지를 위한 수신자 목록 (이미 알림을 보낸 사용자 ID 저장)
            Set<Long> processedUserIds = new HashSet<>();
            processedUserIds.add(userId); // 작성자 본인은 제외

            // 1. 대댓글(REPLY)인 경우: 원댓글 작성자에게 우선 알림
            if (targetReceiverId != null && !processedUserIds.contains(targetReceiverId)) {
                notificationService.sendNotification(
                    targetReceiverId, 
                    userId, 
                    "REPLY", 
                    "회원님의 댓글에 새로운 답글이 달렸습니다.", 
                    "/plans/" + planId, 
                    planId
                );
                processedUserIds.add(targetReceiverId);
            }

            // 2. 플랜 소유자(게시글 작성자)에게 알림
            Long ownerId = plan.getUserId();
            if (!processedUserIds.contains(ownerId)) {
                String type = (request.getParentId() == null) ? "COMMENT" : "REPLY";
                String msg = "'" + plan.getTitle() + "' 계획에 새로운 " + ((request.getParentId() == null) ? "댓글" : "답글") + "이 달렸습니다.";
                
                notificationService.sendNotification(
                    ownerId,
                    userId,
                    type,
                    msg,
                    "/plans/" + planId,
                    planId
                );
                processedUserIds.add(ownerId);
            }

            // 3. 그 외 협업 멤버들에게 알림
            List<PlanMember> members = planMemberMapper.findAllByPlanId(planId);
            for (PlanMember member : members) {
                Long memberId = member.getUserId();
                if (processedUserIds.contains(memberId)) continue;
                
                if ("ACCEPTED".equals(member.getStatus()) || "OWNER".equals(member.getRole())) {
                    String type = (request.getParentId() == null) ? "COMMENT" : "REPLY";
                    String msg = "참여 중인 '" + plan.getTitle() + "' 계획에 새로운 " + ((request.getParentId() == null) ? "댓글" : "답글") + "이 달렸습니다.";

                    notificationService.sendNotification(
                        memberId, 
                        userId, 
                        type, 
                        msg, 
                        "/plans/" + planId, 
                        planId
                    );
                    processedUserIds.add(memberId);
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