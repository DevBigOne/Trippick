package com.trippick.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.trippick.dto.response.TourApiResponse;
import com.trippick.mapper.AttractionMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourApiService {
	// 한국관광공사_국문 관광정보 서비스_GW 오픈 API
	// TourAPI 4.0 (KorService2) 사용
	// https://www.data.go.kr/tcs/dss/selectApiDataDetailView.do?publicDataPk=15101578#/
	
	private final AttractionMapper attractionMapper;
	
	@Value("${tour.api.key}")
	private String serviceKey;
	
	@Value("${tour.api.url}")
	private String baseUrl;
	
	public void fetchAndSaveAttractions() {
		log.info("공공데이터 동기화 시작...");
		
		// Decoding 키를 받아서 코드에서 직접 인코딩 (한국관광공사_국문 관광정보 서비스_GW 매뉴얼 준수)
		String encodedKey = URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);
		
		URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaBasedList2")
				.queryParam("serviceKey", encodedKey)
				.queryParam("numOfRows", 100)
				.queryParam("pageNo", 1)
				.queryParam("MobileOS", "ETC")
				.queryParam("MobileApp", "TripPick")
				.queryParam("_type", "json")
				.build(true)
				.toUri();
		
		log.info("생성된 요청 URL: {}", uri); 
		
		RestClient restClient = RestClient.create();
		
		TourApiResponse response = restClient.get()
				.uri(uri)
				.retrieve()
				.body(TourApiResponse.class);
		
		// 데이터 확인 및 저장
		if (response != null && response.getResponse().getBody().getItems().getItem() != null) {
			for (TourApiResponse.Item item : response.getResponse().getBody().getItems().getItem()) {
				log.info("가져온 관광지: {}",item.getTitle());
				// DB에 저장 (Upsert)
				attractionMapper.upsertAttraction(item);
			}
		}
		
		log.info("동기화 완료!");
	}
}
