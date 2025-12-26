package com.trippick.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 클라이언트에서 WebSocket에 접속할 수 있는 엔드포인트 지정
        // .withSockJS()는 낮은 버전의 브라우저에서도 작동하게 함
        registry.addEndpoint("/ws-stomp")
                .setAllowedOrigins("http://localhost:5173")
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 메시지를 구독(receive)하는 요청의 접두사
        registry.enableSimpleBroker("/sub");
        // 메시지를 발행(send)하는 요청의 접두사
        registry.setApplicationDestinationPrefixes("/pub");
    }
}
