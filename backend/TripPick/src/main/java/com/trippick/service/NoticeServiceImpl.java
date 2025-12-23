package com.trippick.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trippick.mapper.NoticeMapper;
import com.trippick.model.Notice;
import com.trippick.dto.request.NoticeRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Override
    public Map<String, Object> getNotices(String keyword, int page, int limit) {
        int offset = (page - 1) * limit;
        List<Notice> notices = noticeMapper.findAll(keyword, offset, limit);
        int totalCount = noticeMapper.countAll(keyword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("notices", notices);
        result.put("totalCount", totalCount);
        result.put("totalPages", (int) Math.ceil((double) totalCount / limit));
        result.put("currentPage", page);
        return result;
    }

    @Override
    @Transactional
    public com.trippick.model.Notice getNoticeDetail(Long id, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        // 쿠키를 이용한 중복 조회수 증가 방지
        jakarta.servlet.http.Cookie[] cookies = request.getCookies();
        boolean hasViewed = false;
        
        if (cookies != null) {
            for (jakarta.servlet.http.Cookie cookie : cookies) {
                if (cookie.getName().equals("notice_view_" + id)) {
                    hasViewed = true;
                    break;
                }
            }
        }

        if (!hasViewed) {
            noticeMapper.incrementViewCount(id);
            jakarta.servlet.http.Cookie viewCookie = new jakarta.servlet.http.Cookie("notice_view_" + id, "viewed");
            viewCookie.setMaxAge(60 * 60 * 24); // 24시간 유지
            viewCookie.setPath("/");
            response.addCookie(viewCookie);
        }
        
        return noticeMapper.findById(id);
    }

    @Override
    public List<Notice> getPinnedNotices() {
        return noticeMapper.findPinned();
    }

    @Override
    @Transactional
    public void createNotice(Long userId, NoticeRequest request) {
        Notice notice = Notice.builder()
                .userId(userId)
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .isPinned(request.getIsPinned())
                .build();
        noticeMapper.insert(notice);
    }

    @Override
    @Transactional
    public void updateNotice(Long id, NoticeRequest request) {
        Notice notice = noticeMapper.findById(id);
        if (notice != null) {
            notice.setTitle(request.getTitle());
            notice.setContent(request.getContent());
            notice.setCategory(request.getCategory());
            notice.setIsPinned(request.getIsPinned());
            noticeMapper.update(notice);
        }
    }

    @Override
    @Transactional
    public void deleteNotice(Long id) {
        noticeMapper.delete(id);
    }
}
