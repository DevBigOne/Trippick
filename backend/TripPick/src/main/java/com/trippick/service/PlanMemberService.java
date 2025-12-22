package com.trippick.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.mapper.PlanMemberMapper;
import com.trippick.model.PlanMember;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanMemberService {

    private final PlanMemberMapper planMemberMapper;
    private final NotificationService notificationService;

    @Transactional
    public void inviteMember(Long planId, Long userId, Long requestingUserId) {
        // 1. 계획 정보 조회 및 초대 권한 확인 (소유자만 초대 가능)
        com.trippick.model.TravelPlan plan = planMemberMapper.findPlanById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("존재하지 않는 여행 계획입니다.");
        }
        if (!plan.getUserId().equals(requestingUserId)) {
            throw new SecurityException("멤버를 초대할 권한이 없습니다.");
        }

        // 2. 나 자신을 초대하는지 확인
        if (plan.getUserId().equals(userId)) {
            throw new IllegalArgumentException("자기 자신은 초대할 수 없습니다.");
        }

        // 기존 멤버 정보 조회
        PlanMember existingMember = planMemberMapper.findByPlanIdAndUserId(planId, userId);

        if (existingMember != null) {
            // 이미 존재한다면 상태 확인
            if ("REJECTED".equals(existingMember.getStatus())) {
                // 거절했던 사람이면 -> 다시 PENDING으로 상태 변경 (재초대)
                planMemberMapper.updateStatus(existingMember.getId(), "PENDING");
                // 알림 전송 (재초대) - 4개 인자 확인 (plan, receiverId, senderId, memberId)
                sendInvitationNotification(plan, userId, requestingUserId, existingMember.getId());
                return;
            } else {
                // 이미 수락했거나 대기 중이면 예외
                throw new IllegalArgumentException("이미 초대되었거나 멤버인 사용자입니다.");
            }
        }

        // 신규 초대
        PlanMember member = PlanMember.builder()
                .planId(planId)
                .userId(userId)
                .role("EDITOR")
                .status("PENDING")
                .build();

        planMemberMapper.insertMember(member);
        
        // 알림 전송 (신규) - 4개 인자 확인
        sendInvitationNotification(plan, userId, requestingUserId, member.getId());
    }

    public List<Map<String, Object>> getPlanMembers(Long planId) {
        return planMemberMapper.findMembersByPlanId(planId);
    }

    private void sendInvitationNotification(com.trippick.model.TravelPlan plan, Long receiverId, Long senderId, Long memberId) {
        notificationService.sendNotification(
            receiverId,
            senderId,
            "INVITE",
            "'" + plan.getTitle() + "' 계획에서 초대장이 도착했습니다!",
            "/planner",
            memberId
        );
    }

    public List<Map<String, Object>> getPendingInvitations(Long userId) {
        return planMemberMapper.findPendingInvitationsByUserId(userId);
    }

    @Transactional
    public void respondToInvitation(Long memberId, String status) {
        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException("잘못된 요청 상태입니다.");
        }
        
        // 1. 상태 업데이트
        planMemberMapper.updateStatus(memberId, status);

        // 2. 소유자에게 알림 전송 (수락/거절 모두)
        PlanMember member = planMemberMapper.findById(memberId);
        if (member != null) {
            com.trippick.model.TravelPlan plan = planMemberMapper.findPlanById(member.getPlanId());
            if (plan != null) {
                String type = "ACCEPTED".equals(status) ? "INVITATION_ACCEPT" : "INVITATION_REJECT";
                String message = "ACCEPTED".equals(status) 
                    ? "'" + plan.getTitle() + "' 계획 초대가 수락되었습니다!"
                    : "'" + plan.getTitle() + "' 계획 초대가 거절되었습니다.";
                
                notificationService.sendNotification(
                    plan.getUserId(),
                    member.getUserId(),
                    type,
                    message,
                    "/planner/" + plan.getId(),
                    plan.getId()
                );
            }
        }
    }

    @Transactional
    public void leavePlan(Long planId, Long userId) {
        planMemberMapper.deleteMember(planId, userId);
    }

    @Transactional
    public void removeMember(Long planId, Long requestingUserId, Long userIdToRemove) {
        // 1. 계획 정보 조회하여 소유자 확인
        com.trippick.model.TravelPlan plan = planMemberMapper.findPlanById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("존재하지 않는 여행 계획입니다.");
        }
        if (!plan.getUserId().equals(requestingUserId)) {
            throw new SecurityException("멤버를 삭제할 권한이 없습니다.");
        }

        // 2. 소유자 자신은 삭제할 수 없음
        if (plan.getUserId().equals(userIdToRemove)) {
            throw new IllegalArgumentException("계획 소유자는 자신을 삭제할 수 없습니다.");
        }

        // 3. 멤버 삭제
        planMemberMapper.deleteMember(planId, userIdToRemove);

        // 4. 삭제된 멤버에게 통합 알림 전송
        notificationService.sendNotification(
            userIdToRemove,
            requestingUserId,
            "KICK",
            "'" + plan.getTitle() + "' 계획에서 제외되었습니다.",
            "/planner",
            planId
        );
    }
}