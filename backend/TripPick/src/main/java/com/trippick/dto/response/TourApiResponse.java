package com.trippick.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class TourApiResponse {
	// 한국관광공사_국문 관광정보 서비스_GW 오픈 API
	// https://www.data.go.kr/tcs/dss/selectApiDataDetailView.do?publicDataPk=15101578#/
	// GET /areaBasedList2 관광정보조회
	// JSON 구조: response -> body -> items -> item

	private Response response;

	@Getter
	@Setter
	@ToString
	public static class Response {
		private Body body;
	}

	@Getter
	@Setter
	@ToString
	public static class Body {
		private Items items;
		private int numOfRows;
		private int pageNo;
		private int totalCount;
	}

	@Getter
	@Setter
	@ToString
	public static class Items {
		private List<Item> item;
	}

	@Getter
	@Setter
	@ToString
	public static class Item {
		
		// ----------------------------------
		// GET /areaBasedList2GET 관광정보조회
		// ----------------------------------
		
		@JsonProperty("contentid")
		private int contentId;

		@JsonProperty("title")
		private String title;

		@JsonProperty("contenttypeid")
		private int contentTypeId;

		@JsonProperty("areacode")
		private int areaCode;

		@JsonProperty("sigungucode")
		private int siGunGuCode;

		@JsonProperty("firstimage")
		private String firstImage1;

		@JsonProperty("firstimage2")
		private String firstImage2;

		@JsonProperty("mapx")
		private Double longitude;

		@JsonProperty("mapy")
		private Double latitude;

		@JsonProperty("mlevel")
		private Integer mapLevel;

		@JsonProperty("tel")
		private String tel;

		@JsonProperty("addr1")
		private String addr1;

		@JsonProperty("addr2")
		private String addr2;
		
		
		// --------------------------
		// GET /areaCode2 지역코드조회
		// --------------------------
		
		@JsonProperty("code")
		private Integer code;	// 지역,시군구 코드 (시도 코드 또는 구군 코드)
		
		@JsonProperty("name")
		private String name; 	// 지역,시군구 이름 (예: 서울, 강남구)
	}
}
