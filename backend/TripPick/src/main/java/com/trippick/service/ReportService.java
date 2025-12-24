package com.trippick.service;

import com.trippick.dto.request.ReportRequest;
import com.trippick.mapper.CommentMapper;
import com.trippick.mapper.PlannerMapper;
import com.trippick.mapper.ReportMapper;
import com.trippick.model.Report;
import com.trippick.model.TravelPlan;
import com.trippick.model.PlanComment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final PlannerMapper plannerMapper;
    private final CommentMapper commentMapper;

    @Transactional
    public void submitReport(Long reporterId, ReportRequest request) {
        Long reportedUserId = null;

        try {
            // 1. 신고 대상의 작성자 ID 찾기 (안전한 예외 처리 적용)
            if ("PLAN".equals(request.getTargetType())) {
                TravelPlan plan = plannerMapper.findById(request.getTargetId());
                if (plan != null) {
                    reportedUserId = plan.getUserId();
                }
            } else if ("COMMENT".equals(request.getTargetType())) {
                PlanComment comment = commentMapper.findById(request.getTargetId()).orElse(null);
                if (comment != null) {
                    reportedUserId = comment.getUserId();
                }
            }

            if (reportedUserId == null) {
                throw new IllegalArgumentException("이미 삭제되었거나 존재하지 않는 콘텐츠입니다.");
            }
            if (reportedUserId.equals(reporterId)) {
                throw new IllegalArgumentException("자기 자신은 신고할 수 없습니다.");
            }

            // 2. 신고 저장
            Report report = Report.builder()
                    .reporterId(reporterId)
                    .reportedUserId(reportedUserId)
                    .targetType(request.getTargetType())
                    .targetId(request.getTargetId())
                    .reasonCategory(request.getReasonCategory())
                    .reasonDetails(request.getReasonDetails())
                    .build();

            reportMapper.insertReport(report);
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("신고 저장 중 시스템 오류가 발생했습니다.", e);
        }
    }

    public Map<String, Object> getReportsSummary(int page, int limit) {
        int offset = (page - 1) * limit;
        List<Map<String, Object>> reports = reportMapper.findReportsSummary(limit, offset);
        int totalCount = reportMapper.countAllReportedUsers();
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("reports", reports);
        result.put("totalCount", totalCount);
        result.put("totalPages", (int) Math.ceil((double) totalCount / limit));
        result.put("currentPage", page);
        
        return result;
    }

    public List<Report> getReportDetails(Long userId) {
        return reportMapper.findDetailsByReportedUser(userId);
    }
}