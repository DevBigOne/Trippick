package com.trippick.mapper;

import com.trippick.dto.response.NotificationResponse;
import com.trippick.model.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.SQLException;
import java.util.List;

@Mapper
public interface NotificationMapper {
    void insertNotification(Notification notification) throws SQLException;
    List<NotificationResponse> findByReceiverId(@Param("receiverId") Long receiverId, @Param("limit") int limit, @Param("offset") int offset) throws SQLException;
    void markAsRead(@Param("id") Long id) throws SQLException;
    void markAllAsRead(@Param("receiverId") Long receiverId) throws SQLException;
    int countUnread(@Param("receiverId") Long receiverId) throws SQLException;
    int countByReceiverId(@Param("receiverId") Long receiverId) throws SQLException;
    void deleteNotification(@Param("id") Long id) throws SQLException;
}
