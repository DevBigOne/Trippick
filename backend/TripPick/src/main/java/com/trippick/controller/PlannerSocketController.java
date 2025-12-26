package com.trippick.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import java.util.Collection;
// ... (기존 import 유지)

@Slf4j
@Controller
@RequiredArgsConstructor
public class PlannerSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    // 플랜별 접속자 관리 (planId -> Map<sessionId, PresenceInfo>)
    private static final Map<Long, Map<String, PresenceInfo>> activeUsers = new ConcurrentHashMap<>();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PresenceInfo {
        private String sessionId;
        private Long userId;
        private String nickname;
        private String profileImage;
    }

    /**
     * 플랜 입장 알림
     */
    @MessageMapping("/plan/{planId}/join")
    public void joinPlan(@DestinationVariable Long planId, @Payload PresenceInfo presenceInfo, SimpMessageHeaderAccessor headerAccessor) {
        String sessionId = headerAccessor.getSessionId();
        presenceInfo.setSessionId(sessionId);
        
        log.info("User {} joined Plan {} (Session: {})", presenceInfo.getNickname(), planId, sessionId);
        
        activeUsers.computeIfAbsent(planId, k -> new ConcurrentHashMap<>())
                   .put(sessionId, presenceInfo);
        
        broadcastActiveUsers(planId);
    }

    /**
     * 플랜 퇴장 알림
     */
    @MessageMapping("/plan/{planId}/leave")
    public void leavePlan(@DestinationVariable Long planId, SimpMessageHeaderAccessor headerAccessor) {
        String sessionId = headerAccessor.getSessionId();
        if (activeUsers.containsKey(planId)) {
            activeUsers.get(planId).remove(sessionId);
            broadcastActiveUsers(planId);
        }
    }

    /**
     * 사용자의 활동 상태 전송 (타이핑 중 등)
     */
    @MessageMapping("/plan/{planId}/activity")
    public void handleActivity(@DestinationVariable Long planId, @Payload Map<String, Object> activity) {
        messagingTemplate.convertAndSend("/sub/plan/" + planId + "/activity", activity);
    }

    /**
     * 플래너 편집 메시지 처리
     * 클라이언트가 /pub/plan/{planId}/edit 으로 메시지를 보내면 호출됨
     */
    @MessageMapping("/plan/{planId}/edit")
    public void handlePlanEdit(@DestinationVariable Long planId, @Payload Map<String, Object> message) {
        // 해당 플랜을 구독 중인 모든 클라이언트에게 변경 사항 전송
        messagingTemplate.convertAndSend("/sub/plan/" + planId, message);
    }

    private void broadcastActiveUsers(Long planId) {
        if (activeUsers.containsKey(planId)) {
            Collection<PresenceInfo> users = activeUsers.get(planId).values();
            messagingTemplate.convertAndSend("/sub/plan/" + planId + "/users", users);
        }
    }

    /**
     * 예기치 못한 연결 종료 시 세션 정리
     */
    public void handleUnexpectedDisconnect(String sessionId) {
        activeUsers.forEach((planId, users) -> {
            if (users.containsKey(sessionId)) {
                users.remove(sessionId);
                broadcastActiveUsers(planId);
                log.info("Cleaned up session {} from plan {}", sessionId, planId);
            }
        });
    }
}
