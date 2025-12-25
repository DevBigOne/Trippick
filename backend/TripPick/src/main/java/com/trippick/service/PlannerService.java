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
import com.trippick.mapper.PlanMemberMapper;
import com.trippick.mapper.PlannerMapper;
import com.trippick.model.TravelPlan;
import com.trippick.model.PlanMember;
import com.trippick.dto.response.PageResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlannerService {

	private final PlannerMapper plannerMapper;
	private final PlanMemberMapper planMemberMapper;
	private final NotificationService notificationService;

	@Transactional
	public Long createTravelPlan(TravelPlanRequest request) {
		// 여행 계획 기본 정보 저장
		plannerMapper.insertTravelPlan(request);
		Long planId = request.getId(); // insert 후 keyProperty에 의해 채워진 ID

		insertDaysAndPlaces(planId, request);
		
		return planId;
	}

	@Transactional
	public void updateTravelPlan(Long planId, TravelPlanRequest request) {
		// 존재 및 편집 권한 확인 (작성자 OR 멤버)
		validateEditor(planId, request.getUserId());

		request.setId(planId);

		// 메인 정보 수정 (작성자가 아니어도 수정 가능하도록 쿼리 수정 필요할 수 있음 -> 일단 통과)
		// 주의: updateTravelPlan 쿼리에 'AND user_id = #{userId}' 조건이 있다면 작성자만 수정됨.
		// 따라서 Mapper XML의 updateTravelPlan도 수정해야 함.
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
					List<Map<String, Object>> placeMaps = day.getPlaces().stream().map(p -> {
						Map<String, Object> map = new HashMap<>();
						map.put("attractionId", p.getAttractionId());
						map.put("memo", p.getMemo());
						map.put("cost", p.getCost());
						map.put("tags", p.getTags());
						return map;
					}).collect(java.util.stream.Collectors.toList());

					Map<String, Object> params = new HashMap<>();
					params.put("planId", planId);
					params.put("dayNumber", day.getDayNumber());
					params.put("places", placeMaps);
					plannerMapper.insertPlanPlaces(params);
				}
			}
		}
	}

	public PageResponse<TravelPlanResponse> getMyTravelPlans(Long userId, String keyword, String sort, int page, int size) {
		int totalElements = plannerMapper.countMyTravelPlans(userId, keyword);
		int totalPages = (int) Math.ceil((double) totalElements / size);
		int offset = page * size;

		List<TravelPlanResponse> content = plannerMapper.selectMyTravelPlans(userId, keyword, sort, size, offset);

		return PageResponse.<TravelPlanResponse>builder()
				.content(content)
				.currPageNum(page)
				.totalPageCount(totalPages)
				.totalElementCount(totalElements)
				.pageSize(size)
				.build();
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



	@Transactional(readOnly = true)
	public PageResponse<TravelPlanResponse> getPublicTravelPlans(int page, int size, String keyword, String sort) {
		long totalElements = plannerMapper.countPublicTravelPlans(keyword);
		int totalPages = (int) Math.ceil((double) totalElements / size);
		int offset = page * size;
		
		List<TravelPlanResponse> content = plannerMapper.selectPublicTravelPlans(size, offset, keyword, sort);
		
		return PageResponse.<TravelPlanResponse>builder()
				.content(content)
				.currPageNum(page)
				.totalPageCount(totalPages)
				.totalElementCount(totalElements)
				.pageSize(size)
				.build();
	}

	@Transactional(readOnly = true)
	public List<String> getPopularTags() {
		return plannerMapper.selectPopularTags();
	}

	@Transactional(readOnly = true)
	public List<TravelPlanResponse> getHotPlans() {
		return plannerMapper.selectHotPlans();
	}

	@Transactional
	public Long forkTravelPlan(Long sourcePlanId, Long targetUserId) {
		// 원본 플랜 조회 (Fork 시에는 좋아요 여부 불필요하므로 userId=null)
		TravelPlanDetailResponse sourcePlan = plannerMapper.selectTravelPlanDetail(sourcePlanId, null);
		if (sourcePlan == null) {
			throw new IllegalArgumentException("존재하지 않는 여행 계획입니다.");
		}

		TravelPlanRequest newPlanReq = new TravelPlanRequest();
		newPlanReq.setUserId(targetUserId);
		newPlanReq.setOriginalPlanId(sourcePlanId);
		newPlanReq.setTitle("[Fork] " + sourcePlan.getTitle());
		newPlanReq.setDescription(sourcePlan.getDescription());
		newPlanReq.setThumbnailUrl(sourcePlan.getThumbnailUrl());
		newPlanReq.setStartDate(sourcePlan.getStartDate().toString());
		newPlanReq.setEndDate(sourcePlan.getEndDate().toString());
		newPlanReq.setTotalCost(sourcePlan.getTotalCost());
		newPlanReq.setTags(sourcePlan.getTags());

		plannerMapper.insertTravelPlan(newPlanReq);
		Long newPlanId = newPlanReq.getId();

		if (sourcePlan.getDays() != null) {
			List<PlanDayRequest> dayRequests = sourcePlan.getDays().stream().map(d -> {
				PlanDayRequest dayReq = new PlanDayRequest();
				dayReq.setDayNumber(d.getDayNumber());
				dayReq.setDate(d.getDate().toString());
				dayReq.setTitle(d.getTitle());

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
			insertDaysAndPlaces(newPlanId, newPlanReq);
		}

		plannerMapper.incrementForkCount(sourcePlanId);

		// 알림 전송
		if (!sourcePlan.getUserId().equals(targetUserId)) {
			notificationService.sendNotification(
					sourcePlan.getUserId(),
					targetUserId,
					"COMMUNITY_FORK",
					"회원님의 계획을 다른 사용자가 복사했습니다.",
					"/plans/" + newPlanId,
					newPlanId
			);
		}

		return newPlanId;
	}

	@Transactional
	public void deleteTravelPlan(Long planId, Long userId) {
		validateOwner(planId, userId);
		plannerMapper.deletePlanPlaces(planId);
		plannerMapper.deletePlanDays(planId);
		plannerMapper.deletePlan(planId);
	}

	// 편집 권한 검증 (작성자 또는 멤버)
	private void validateEditor(Long planId, Long userId) {
		TravelPlan plan = plannerMapper.findById(planId);
		if (plan == null) {
			throw new RuntimeException("존재하지 않는 여행 계획입니다.");
		}

		// 1. 작성자 확인
		if (plan.getUserId().equals(userId)) {
			return;
		}

		// 2. 멤버 확인 (ACCEPTED 상태인 경우)
		PlanMember member = planMemberMapper.findByPlanIdAndUserId(planId, userId);
		if (member != null && "ACCEPTED".equals(member.getStatus())) {
			return;
		}

		throw new AccessDeniedException("권한이 없습니다.");
	}

	// 권한 검증 헬퍼 메서드 (삭제용 - 작성자만 가능)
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

			// 알림 전송
			TravelPlan plan = plannerMapper.findById(planId);
			if (plan != null && !plan.getUserId().equals(userId)) {
				notificationService.sendNotification(
						plan.getUserId(),
						userId,
						"COMMUNITY_LIKE",
						"회원님의 계획을 좋아합니다.",
						"/plans/" + planId,
						planId);
			}
		}
	}
}
