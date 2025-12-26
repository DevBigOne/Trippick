package com.trippick.handler;

import com.trippick.controller.PlannerSocketController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final PlannerSocketController plannerSocketController;

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        log.info("WebSocket Session Disconnected: {}", sessionId);
        
        // PlannerSocketController의 전역 세션 관리가 필요할 수 있음
        // 현재는 클라이언트가 명시적으로 leave를 호출하지만, 여기서도 처리해주는 것이 안전함
        // 하지만 PlannerSocketController에서 sessionId를 key로 사용하고 있으므로 
        // 모든 플랜을 순회하며 해당 sessionId를 제거해야 함
        plannerSocketController.handleUnexpectedDisconnect(sessionId);
    }
}
