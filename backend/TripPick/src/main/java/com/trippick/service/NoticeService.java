package com.trippick.service;

import java.util.List;
import java.util.Map;
import com.trippick.model.Notice;
import com.trippick.dto.request.NoticeRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface NoticeService {
    Map<String, Object> getNotices(String keyword, int page, int limit);
    Notice getNoticeDetail(Long id, HttpServletRequest request, HttpServletResponse response);
    List<Notice> getPinnedNotices();
    
    // 관리자
    void createNotice(Long userId, NoticeRequest request);
    void updateNotice(Long id, NoticeRequest request);
    void deleteNotice(Long id);
}
