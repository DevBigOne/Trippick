package com.trippick.service;

import com.trippick.dto.response.NotificationResponse;
import com.trippick.mapper.NotificationMapper;
import com.trippick.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void sendNotification(Long receiverId, Long senderId, String type, String message, String relatedUrl, Long relatedId) {
        try {
            Notification notification = Notification.builder()
                    .receiverId(receiverId)
                    .senderId(senderId)
                    .type(type)
                    .message(message)
                    .relatedUrl(relatedUrl)
                    .relatedId(relatedId)
                    .build();

            notificationMapper.insertNotification(notification);

            // WebSocket 실시간 전송
            messagingTemplate.convertAndSend("/sub/user/" + receiverId + "/notifications", 
                Map.of(
                    "id", notification.getId(),
                    "type", type,
                    "message", message,
                    "relatedUrl", relatedUrl,
                    "relatedId", relatedId,
                    "createdAt", java.time.LocalDateTime.now()
                )
            );
        } catch (SQLException e) {
            throw new RuntimeException("알림 저장 실패", e);
        }
    }

    public Map<String, Object> getNotifications(Long userId, int page, int size) {
        try {
            int offset = (page - 1) * size;
            List<NotificationResponse> notifications = notificationMapper.findByReceiverId(userId, size, offset);
            int totalCount = notificationMapper.countByReceiverId(userId);

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("notifications", notifications);
            response.put("totalCount", totalCount);

            return response;
        } catch (SQLException e) {
            throw new RuntimeException("알림 조회 실패", e);
        }
    }

    @Transactional
    public void markAsRead(Long id) {
        try {
            notificationMapper.markAsRead(id);
        } catch (SQLException e) {
            throw new RuntimeException("알림 상태 변경 실패", e);
        }
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        try {
            notificationMapper.markAllAsRead(userId);
        } catch (SQLException e) {
            throw new RuntimeException("알림 상태 변경 실패", e);
        }
    }

    public int getUnreadCount(Long userId) {
        try {
            return notificationMapper.countUnread(userId);
        } catch (SQLException e) {
            throw new RuntimeException("미확인 알림 수 조회 실패", e);
        }
    }
}
