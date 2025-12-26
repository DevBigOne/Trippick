package com.trippick.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.trippick.model.Notice;

@Mapper
public interface NoticeMapper {
    // 공통
    List<Notice> findAll(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
    int countAll(@Param("keyword") String keyword);
    Notice findById(Long id);
    void incrementViewCount(Long id);
    List<Notice> findPinned();

    // 관리자 전용
    void insert(Notice notice);
    void update(Notice notice);
    void delete(Long id);
}
