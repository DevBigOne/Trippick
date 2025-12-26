package com.trippick.mapper;

import com.trippick.model.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {
    void insertReport(Report report);
    
    // 관리자용: 신고 목록 조회 (유저별 신고 합계 포함)
    List<Map<String, Object>> findReportsSummary(@Param("limit") int limit, @Param("offset") int offset);
    
    // 특정 사용자에 대한 신고 상세 사유 목록 조회
    List<Report> findDetailsByReportedUser(Long reportedUserId);
    
    // 사용자별 누적 신고 횟수 카운트
    int countTotalReportsByUser(Long reportedUserId);

    // 전체 신고된 사용자 수 카운트 (페이징용)
    int countAllReportedUsers();
}
