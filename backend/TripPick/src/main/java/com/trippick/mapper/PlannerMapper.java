package com.trippick.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.dto.UserDto;
import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.dto.response.TravelPlanResponse;
import com.trippick.dto.response.TravelPlanDetailResponse;
import com.trippick.model.TravelPlan;

@Mapper
public interface PlannerMapper {

	// 여행 계획 기본 정보 저장 (PK 반환)
	void insertTravelPlan(TravelPlanRequest request);

	// 여행 일자 정보 저장
	void insertPlanDays(@Param("planId") Long planId, @Param("days") List<PlanDayRequest> days);

	// 여행 장소 정보 저장
	void insertPlanPlaces(Map<String, Object> params);

	// 나의 여행 계획 조회
	// 내 여행 계획 조회 (페이징 및 검색 포함)
	List<TravelPlanResponse> selectMyTravelPlans(@Param("userId") Long userId, @Param("keyword") String keyword, @Param("sort") String sort, @Param("limit") int limit, @Param("offset") int offset);

	// 내 여행 계획 총 개수 조회
	int countMyTravelPlans(@Param("userId") Long userId, @Param("keyword") String keyword);

	// 여행 계획 상세 조회 (JOIN 포함: 일자, 장소, 사진 등 전체 데이터)
	TravelPlanDetailResponse selectTravelPlanDetail(@Param("planId") Long planId, @Param("userId") Long userId);

	// 여행 계획 수정
	void updateTravelPlan(TravelPlanRequest request);

	// 여행 계획 일자 삭제
	void deletePlanDays(Long planId);

	// 여행 계획 장소 삭제
	void deletePlanPlaces(Long planId);

	// 여행 계획 본체 삭제
	void deletePlan(Long planId);

	// 여행 계획 기본 정보 조회 (단일 테이블: 존재 여부 및 권한 확인용)
	TravelPlan findById(Long id);

	// 공개 여행 계획 목록(커뮤니티) 조회 (페이지네이션 + 검색 + 정렬)
	List<TravelPlanResponse> selectPublicTravelPlans(
		@Param("limit") int limit, 
		@Param("offset") int offset, 
		@Param("keyword") String keyword, 
		@Param("sort") String sort
	);

	// 공개 여행 계획 전체 개수 조회 (검색 필터 포함)
	long countPublicTravelPlans(@Param("keyword") String keyword);

	// 인기 태그 목록 조회 (상위 10개)
	List<String> selectPopularTags();

	// 인기 여행 계획(Hot Plans) 조회
	List<TravelPlanResponse> selectHotPlans();

	// 사용자 통계 조회 메서드 추가
	UserDto selectUserStats(Long userId);

	// Fork 카운트 증가
	void incrementForkCount(Long planId);

	// 조회수 증가
	void incrementViewCount(Long planId);

	// [travel_plans 테이블] 좋아요 카운트 증가
	void incrementLikeCount(Long planId);

	// [travel_plans 테이블] 좋아요 카운트 감소
	void decrementLikeCount(Long planId);

	// [plan_likes 테이블] 좋아요 여부 확인 (중복 방지)
	boolean checkLike(@Param("planId") Long planId, @Param("userId") Long userId);

	// [plan_likes 테이블] 좋아요 기록 추가
	void insertLike(@Param("planId") Long planId, @Param("userId") Long userId);

	// [plan_likes 테이블] 좋아요 기록 삭제
	void deleteLike(@Param("planId") Long planId, @Param("userId") Long userId);

}
