package com.trippick.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class PlannerSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 플래너 편집 메시지 처리
     * 클라이언트가 /pub/plan/{planId}/edit 으로 메시지를 보내면 호출됨
     */
    @MessageMapping("/plan/{planId}/edit")
    public void handlePlanEdit(@DestinationVariable Long planId, @Payload Map<String, Object> message) {
        log.info("Plan Edit Message received for Plan {}: {}", planId, message);
        
        // 해당 플랜을 구독 중인 모든 클라이언트에게 변경 사항 전송
        // 클라이언트는 /sub/plan/{planId} 를 구독하고 있어야 함
        messagingTemplate.convertAndSend("/sub/plan/" + planId, message);
    }
}
