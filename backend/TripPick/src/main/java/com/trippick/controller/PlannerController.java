package com.trippick.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.dto.response.TravelPlanResponse;
import com.trippick.dto.response.TravelPlanDetailResponse;
import com.trippick.service.PlannerService;
import com.trippick.model.User;
import com.trippick.dto.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Planner API", description = "여행 계획(플래너) 관련 API")
public class PlannerController {

	private final PlannerService plannerService;

	@Operation(summary = "여행 계획 저장", description = "사용자가 작성한 여행 계획(일정, 장소 포함)을 DB에 저장합니다.")
	@PostMapping
	public ResponseEntity<?> createPlan(@AuthenticationPrincipal User user, @RequestBody TravelPlanRequest request) {
		// 로그인 한 사용자 id 넣기
		request.setUserId(user.getId());

		try {
			Long planId = plannerService.createTravelPlan(request);
			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "여행 계획이 저장되었습니다.", "planId", planId));
		} catch (Exception e) {
			log.error("여행 계획 저장 실패", e);
			return ResponseEntity.internalServerError()
					.body(Map.of("status", "error", "message", e.getMessage()));
		}
	}

	@Operation(summary = "여행 계획 수정", description = "기존 여행 계획을 수정합니다. (일정 및 장소 포함)")
	@PutMapping("/{planId}")
	public ResponseEntity<?> updatePlan(@PathVariable Long planId, @AuthenticationPrincipal User user,
			@RequestBody TravelPlanRequest request) {
		// 로그인된 사용자의 ID를 요청 객체에 설정
		request.setUserId(user.getId());
		try {
			plannerService.updateTravelPlan(planId, request);
			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "여행 계획이 수정되었습니다."));
		} catch (Exception e) {
			log.error("여행 계획 수정 실패", e);
			return ResponseEntity.internalServerError()
					.body(Map.of("status", "error", "message", e.getMessage()));
		}
	}

	@Operation(summary = "내 여행 계획 조회", description = "로그인한 사용자의 여행 계획 목록을 조회합니다.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "조회 성공"),
			@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	@GetMapping("/my")
	public ResponseEntity<?> getMyPlans(
			@AuthenticationPrincipal User user,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "latest") String sort,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "16") int size) {
		Long userId = user.getId(); // 실제 로그인한 유저 ID 사용

		try {
			PageResponse<TravelPlanResponse> plans = plannerService.getMyTravelPlans(userId, keyword, sort, page, size);
			return ResponseEntity.ok(plans);
		} catch (Exception e) {
			log.error("내 여행 계획 조회 실패", e);
			return ResponseEntity.internalServerError().build();
		}
	}

	@Operation(summary = "여행 계획 상세 조회", description = "여행 계획 ID로 상세 정보(일정, 장소 포함)를 조회합니다.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "조회 성공"),
			@ApiResponse(responseCode = "404", description = "존재하지 않는 계획"),
			@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	@GetMapping("/{planId}")
	public ResponseEntity<TravelPlanDetailResponse> getTravelPlanDetail(@PathVariable Long planId,
			@AuthenticationPrincipal User user) {
		try {
			Long userId = (user != null) ? user.getId() : null;
			TravelPlanDetailResponse detail = plannerService.getTravelPlanDetail(planId, userId);
			if (detail == null) {
				return ResponseEntity.notFound().build();
			}
			return ResponseEntity.ok(detail);
		} catch (Exception e) {
			log.error("여행 계획 상세 조회 실패", e);
			return ResponseEntity.internalServerError().build();
		}
	}

	@Operation(summary = "커뮤니티 여행 계획 목록 조회", description = "공개된 여행 계획 목록을 조회합니다. 검색 및 정렬 기능을 포함합니다.")
	@GetMapping("/public")
	public ResponseEntity<PageResponse<TravelPlanResponse>> getPublicPlans(
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "16") int size,
		@RequestParam(required = false) String keyword,
		@RequestParam(defaultValue = "latest") String sort
	) {
		PageResponse<TravelPlanResponse> plans = plannerService.getPublicTravelPlans(page, size, keyword, sort);
		return ResponseEntity.ok(plans);
	}

	@Operation(summary = "인기 태그 목록 조회", description = "커뮤니티에서 가장 많이 사용된 태그 상위 10개를 조회합니다.")
	@GetMapping("/tags/popular")
	public ResponseEntity<List<String>> getPopularTags() {
		List<String> tags = plannerService.getPopularTags();
		return ResponseEntity.ok(tags);
	}

	@Operation(summary = "인기 여행 계획 Top 5 조회", description = "자정마다 갱신된(가정) 인기 여행 계획을 조회합니다.")
	@GetMapping("/hot")
	public ResponseEntity<List<TravelPlanResponse>> getHotPlans() {
		List<TravelPlanResponse> plans = plannerService.getHotPlans();
		return ResponseEntity.ok(plans);
	}

	@Operation(summary = "여행 계획 Fork (복사)", description = "다른 사용자의 여행 계획을 내 보관함으로 복사합니다.")
	@PostMapping("/{planId}/fork")
	public ResponseEntity<?> forkPlan(@PathVariable Long planId, @AuthenticationPrincipal User user) {

		// 로그인 여부 확인
		if (user == null) {
			return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
		}

		// 사용자 ID 추출 (Details 구현체에 따라 다름, 여기선 단순화)
		// 실제로는 CustomUserDetails 캐스팅 필요
		// Long userId = ((CustomUserDetails)
		// authentication.getPrincipal()).getUserId();

		Long userId = user.getId();
		try {
			Long newPlanId = plannerService.forkTravelPlan(planId, userId);

			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "여행 계획이 성공적으로 복사되었습니다.", "newPlanId", newPlanId));
		} catch (Exception e) {
			log.error("여행 계획 Fork 실패", e);
			return ResponseEntity.internalServerError().body(Map.of("status", "error", "message", e.getMessage()));
		}
	}

	@Operation(summary = "여행 계획 삭제", description = "자신의 여행 계획을 삭제합니다.")
	@DeleteMapping("/{planId}")
	public ResponseEntity<?> deletePlan(@PathVariable Long planId, @AuthenticationPrincipal User user) {
		Long userId = user.getId();

		try {
			plannerService.deleteTravelPlan(planId, userId);
			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "여행 계획이 삭제되었습니다."));
		} catch (Exception e) {
			log.error("여행 계획 삭제 실패", e);
			return ResponseEntity.internalServerError()
					.body(Map.of("status", "error", "message", e.getMessage()));
		}
	}

	@Operation(summary = "조회수 증가", description = "여행 계획 조회수를 1 증가시킵니다.")
	@PostMapping("/{planId}/view")
	public ResponseEntity<?> increaseViewCount(@PathVariable Long planId) {
		try {
			plannerService.increaseViewCount(planId);
			return ResponseEntity.ok().build();
		} catch (Exception e) {
			log.error("조회수 증가 실패", e);
			return ResponseEntity.internalServerError().build();
		}
	}

	@Operation(summary = "좋아요 토글", description = "여행 계획 좋아요를 설정하거나 취소합니다.")
	@PostMapping("/{planId}/like")
	public ResponseEntity<?> toggleLike(@PathVariable Long planId, @AuthenticationPrincipal User user) {
		if (user == null) {
			return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
		}

		try {
			plannerService.toggleLike(planId, user.getId());
			return ResponseEntity.ok()
					.body(Map.of("status", "success", "message", "좋아요 상태가 변경되었습니다."));
		} catch (Exception e) {
			log.error("좋아요 토글 실패", e);
			return ResponseEntity.internalServerError()
					.body(Map.of("status", "error", "message", e.getMessage()));
		}
	}
}
