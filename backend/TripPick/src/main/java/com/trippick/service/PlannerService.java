package com.trippick.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.dto.response.TravelPlanResponse;
import com.trippick.dto.response.TravelPlanDetailResponse;
import com.trippick.mapper.PlannerMapper;
import com.trippick.model.TravelPlan;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlannerService {

	private final PlannerMapper plannerMapper;

	@Transactional
	public void createTravelPlan(TravelPlanRequest request) {
		// 여행 계획 기본 정보 저장
		plannerMapper.insertTravelPlan(request);
		Long planId = request.getId(); // insert 후 keyProperty에 의해 채워진 ID

		insertDaysAndPlaces(planId, request);
	}

	@Transactional
	public void updateTravelPlan(Long planId, TravelPlanRequest request) {
		// 존재 및 권한 확인 (Optimization with Helper)
		validateOwner(planId, request.getUserId());

		request.setId(planId);

		// 메인 정보 수정
		plannerMapper.updateTravelPlan(request);

		// 기존 하위 데이터 삭제
		plannerMapper.deletePlanPlaces(planId);
		plannerMapper.deletePlanDays(planId);

		// 새 하위 데이터 등록
		insertDaysAndPlaces(planId, request);
	}

	// 하위 데이터(일자, 장소) 등록 공통 로직
	private void insertDaysAndPlaces(Long planId, TravelPlanRequest request) {
		if (request.getDays() != null && !request.getDays().isEmpty()) {
			plannerMapper.insertPlanDays(planId, request.getDays());

			for (PlanDayRequest day : request.getDays()) {
				if (day.getPlaces() != null && !day.getPlaces().isEmpty()) {
					// PlanPlaceRequest DTO를 Map으로 변환하여 Mapper에 전달
					// (Mapper XML이 Map을 기대하는 레거시 구조 호환)
					List<Map<String, Object>> placeMaps = day.getPlaces().stream().map(p -> {
						Map<String, Object> map = new HashMap<>();
						map.put("attractionId", p.getAttractionId());
						map.put("memo", p.getMemo());
						map.put("cost", p.getCost());
						// DTO에서 tags는 List<String>이므로 JSON 문자열 처리 등의 변환이 필요할 수 있음
						// TypeHandler가 동작한다면 그대로 List 전달
						map.put("tags", p.getTags());
						return map;
					}).collect(java.util.stream.Collectors.toList());

					Map<String, Object> params = new HashMap<>();
					params.put("planId", planId);
					params.put("dayNumber", day.getDayNumber());
					params.put("places", placeMaps); // Map 리스트 전달
					plannerMapper.insertPlanPlaces(params);
				}
			}
		}
	}

	public List<TravelPlanResponse> getMyTravelPlans(Long userId) {
		return plannerMapper.selectMyTravelPlans(userId);
	}

	/**
	 * 여행 계획 상세 조회
	 *
	 * @param planId 계획 ID
	 * @param userId 조회하는 사용자 ID (좋아요 여부 확인용, 비로그인 시 null)
	 * @return 계층 구조화된 상세 정보
	 */
	@Transactional(readOnly = true)
	public TravelPlanDetailResponse getTravelPlanDetail(Long planId, Long userId) {
		return plannerMapper.selectTravelPlanDetail(planId, userId);
	}

	// 공개 여행 계획 목록(커뮤니티) 조회
	@Transactional(readOnly = true)
	public List<TravelPlanResponse> getPublicTravelPlans(String keyword, String sort) {
		// 현재는 검색/정렬 없이 기본 목록만 반환 (추후 Mapper XML에 동적 쿼리 추가 시 연동)
		return plannerMapper.selectPublicTravelPlans();
	}

	// 여행 계획 Fork (복사)
	@Transactional
	public Long forkTravelPlan(Long sourcePlanId, Long targetUserId) {
		// 원본 플랜 조회 (Fork 시에는 좋아요 여부 불필요하므로 userId=null)
		TravelPlanDetailResponse sourcePlan = plannerMapper.selectTravelPlanDetail(sourcePlanId, null);
		if (sourcePlan == null) {
			throw new IllegalArgumentException("존재하지 않는 여행 계획입니다.");
		}

		// 새 플랜 Request 생성
		TravelPlanRequest newPlanReq = new TravelPlanRequest();
		newPlanReq.setUserId(targetUserId);
		newPlanReq.setOriginalPlanId(sourcePlanId); // 원본 ID 기록
		newPlanReq.setTitle("[Fork] " + sourcePlan.getTitle());
		newPlanReq.setDescription(sourcePlan.getDescription());
		newPlanReq.setThumbnailUrl(sourcePlan.getThumbnailUrl());
		newPlanReq.setStartDate(sourcePlan.getStartDate().toString());
		newPlanReq.setEndDate(sourcePlan.getEndDate().toString());
		newPlanReq.setTotalCost(sourcePlan.getTotalCost());
		newPlanReq.setTags(sourcePlan.getTags());

		// 새 플랜 저장 (여기서 ID 생성됨)
		plannerMapper.insertTravelPlan(newPlanReq);
		Long newPlanId = newPlanReq.getId();

		// 일자(Days) 및 장소(Places) 복사
		if (sourcePlan.getDays() != null) {
			List<PlanDayRequest> dayRequests = sourcePlan.getDays().stream().map(d -> {
				PlanDayRequest dayReq = new PlanDayRequest();
				dayReq.setDayNumber(d.getDayNumber());
				dayReq.setDate(d.getDate().toString());
				dayReq.setTitle(d.getTitle());

				// 장소 변환
				if (d.getPlaces() != null) {
					List<com.trippick.dto.request.PlanPlaceRequest> placeRequests = d.getPlaces().stream().map(p -> {
						com.trippick.dto.request.PlanPlaceRequest placeReq = new com.trippick.dto.request.PlanPlaceRequest();
						placeReq.setAttractionId(p.getAttractionId().intValue());
						placeReq.setMemo(p.getMemo());
						placeReq.setCost(p.getCost());
						placeReq.setTags(p.getTags());
						return placeReq;
					}).collect(java.util.stream.Collectors.toList());

					dayReq.setPlaces(placeRequests);
				}
				return dayReq;
			}).collect(java.util.stream.Collectors.toList());

			newPlanReq.setDays(dayRequests);

			// 재사용 가능한 공통 메서드 호출
			insertDaysAndPlaces(newPlanId, newPlanReq);
		}

		// 원본 카운트 증가
		plannerMapper.incrementForkCount(sourcePlanId);

		return newPlanId;
	}

	@Transactional
	public void deleteTravelPlan(Long planId, Long userId) {
		// 존재 및 권한 확인
		validateOwner(planId, userId);

		// 하위 데이터 먼저 삭제 (FK 제약조건 고려)
		plannerMapper.deletePlanPlaces(planId);
		plannerMapper.deletePlanDays(planId);

		// 플랜 본체 삭제
		plannerMapper.deletePlan(planId);
	}

	// 권한 검증 헬퍼 메서드
	private TravelPlan validateOwner(Long planId, Long userId) {
		TravelPlan plan = plannerMapper.findById(planId);
		if (plan == null) {
			throw new RuntimeException("존재하지 않는 여행 계획입니다.");
		}
		if (!plan.getUserId().equals(userId)) {
			throw new AccessDeniedException("권한이 없습니다.");
		}
		return plan;
	}

	@Transactional
	public void increaseViewCount(Long planId) {
		plannerMapper.incrementViewCount(planId);
	}

	@Transactional
	public void toggleLike(Long planId, Long userId) {
		// 중복 방지 및 토글
		if (plannerMapper.checkLike(planId, userId)) {
			// 이미 좋아요를 누른 상태 -> 취소
			plannerMapper.deleteLike(planId, userId);
			plannerMapper.decrementLikeCount(planId);
		} else {
			// 아직 안 누른 상태 -> 추가
			plannerMapper.insertLike(planId, userId);
			plannerMapper.incrementLikeCount(planId);
		}
	}
}
