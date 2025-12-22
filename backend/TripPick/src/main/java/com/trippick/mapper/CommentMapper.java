package com.trippick.mapper;

import com.trippick.dto.response.PlanCommentResponse;
import com.trippick.model.PlanComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Mapper
public interface CommentMapper {
    void insertComment(PlanComment comment) throws SQLException;
    void updateComment(PlanComment comment) throws SQLException;
    void deleteComment(Long id) throws SQLException;
    
    Optional<PlanComment> findById(Long id) throws SQLException;
    List<PlanCommentResponse> findCommentsByPlanId(@Param("planId") Long planId, @Param("userId") Long userId) throws SQLException;
    
    // 댓글 좋아요 관련
    int checkLike(@Param("commentId") Long commentId, @Param("userId") Long userId) throws SQLException;
    void insertLike(@Param("commentId") Long commentId, @Param("userId") Long userId) throws SQLException;
    void deleteLike(@Param("commentId") Long commentId, @Param("userId") Long userId) throws SQLException;
    int getLikeCount(Long commentId) throws SQLException;
}
