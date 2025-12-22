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
    private final org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void inviteMember(Long planId, Long userId) {
        // 나 자신을 초대하는지 확인 (userId는 초대 대상, 아래는 작성자 ID를 가져오는 로직 필요하지만, 
        // 컨트롤러에서 처리하거나 여기서 TravelPlan을 조회해서 비교)
        com.trippick.model.TravelPlan plan = planMemberMapper.findPlanById(planId);
        if (plan != null && plan.getUserId().equals(userId)) {
            throw new IllegalArgumentException("자기 자신은 초대할 수 없습니다.");
        }

        // 기존 멤버 정보 조회
        PlanMember existingMember = planMemberMapper.findByPlanIdAndUserId(planId, userId);

        if (existingMember != null) {
            // 이미 존재한다면 상태 확인
            if ("REJECTED".equals(existingMember.getStatus())) {
                // 거절했던 사람이면 -> 다시 PENDING으로 상태 변경 (재초대)
                planMemberMapper.updateStatus(existingMember.getId(), "PENDING");
                // 알림 전송 (재초대)
                sendInvitationNotification(userId);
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
        
        // 알림 전송 (신규)
        sendInvitationNotification(userId);
    }

    private void sendInvitationNotification(Long userId) {
        messagingTemplate.convertAndSend("/sub/user/" + userId + "/notifications", 
            java.util.Map.of("type", "INVITATION", "message", "새로운 여행 계획 초대장이 도착했습니다!"));
    }

    public List<Map<String, Object>> getPendingInvitations(Long userId) {
        return planMemberMapper.findPendingInvitationsByUserId(userId);
    }

    @Transactional
    public void respondToInvitation(Long memberId, String status) {
        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException("잘못된 요청 상태입니다.");
        }
        planMemberMapper.updateStatus(memberId, status);
    }

    @Transactional
    public void leavePlan(Long planId, Long userId) {
        planMemberMapper.deleteMember(planId, userId);
    }
}
