package com.trippick.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.trippick.dto.response.TourApiResponse;
import com.trippick.mapper.AttractionMapper;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourApiService {
	
	private final AttractionMapper attractionMapper;
	private final PlatformTransactionManager transactionManager;
	
	@Value("${tour.api.key:}")
	private String serviceKey;
	
	@Value("${tour.api.url}")
	private String baseUrl;
	
	private RestClient restClient;
	private TransactionTemplate transactionTemplate;
	
	@PostConstruct
	public void init() {
		this.restClient = RestClient.create();
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}
	
	// 기존 호출 방식을 위한 오버로딩 메서드
	public void fetchAndSaveAttractions() {
		fetchAndSaveAttractions(null);
	}

	// 공공데이터 동기화 (외부에서 키를 주입받음)
	public void fetchAndSaveAttractions(String manualServiceKey) {
		String targetKey = (manualServiceKey != null && !manualServiceKey.isEmpty()) ? manualServiceKey : serviceKey;
		if (targetKey == null || targetKey.isEmpty()) {
			log.error("Service Key가 설정되지 않았습니다.");
			return;
		}
		
		// API 키 인코딩 (Decoding 키를 받아서 직접 인코딩)
		String targetEncodedKey = URLEncoder.encode(targetKey, StandardCharsets.UTF_8);
		
		// 선행 처리: 지역 코드 동기화
		syncAreaCodes(targetEncodedKey);
		// 선행 처리: 콘텐츠 타입 동기화
		syncContentTypes();
		
		log.info("공공데이터 동기화 시작...");
		
		int pageNo = 1;			// 현재 페이지 번호
		int numOfRows = 1000;	// 한 페이지에 가져올 개수
		
		while (true) {
			try {
				URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaBasedList2")
						.queryParam("serviceKey", targetEncodedKey)
						.queryParam("numOfRows", numOfRows)
						.queryParam("pageNo", pageNo)
						.queryParam("MobileOS", "ETC")
						.queryParam("MobileApp", "TripPick")
						.queryParam("_type", "json")
						.build(true)
						.toUri();
				
				log.info("API 요청 중... (Page: {})", pageNo);
				
				TourApiResponse response = restClient.get()
						.uri(uri)
						.retrieve()
						.body(TourApiResponse.class);
				
				if (response != null && response.getResponse().getBody().getItems().getItem() != null) {
					List<TourApiResponse.Item> items = response.getResponse().getBody().getItems().getItem();

                    transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                        @Override
                        protected void doInTransactionWithoutResult(TransactionStatus status) {
                            for (TourApiResponse.Item item : items) {
                                try {
                                    attractionMapper.upsertAttraction(item);
                                } catch (Exception e) {
                                    log.error("데이터 저장 실패 (Title: {}): {}", item.getTitle(), e.getMessage());
                                }
                            }
                        }
                    });
					
					log.info("{}페이지 저장 완료 ({}개)", pageNo, items.size());
					
					if (items.size() < numOfRows) {
						break;
					}
					pageNo++;
					Thread.sleep(500);
				} else {
					break;
				}			
			} catch (Exception e) {
				log.error("동기화 중 에러 발생 (Page: {}): {}", pageNo, e.getMessage());
				break;
			}
		}
		log.info("공공데이터 동기화가 완료되었습니다.");
	}
	
	public void syncAreaCodes(String targetEncodedKey) {
		log.info("지역 코드(시도/구군) 동기화 시작...");
		try {
			URI sidoUri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaCode2")
					.queryParam("serviceKey", targetEncodedKey)
					.queryParam("numOfRows", 100)
					.queryParam("MobileOS", "ETC")
					.queryParam("MobileApp", "TripPick")
					.queryParam("_type", "json")
					.build(true)
					.toUri();
			
			TourApiResponse sidoResponse = restClient.get()
					.uri(sidoUri)
					.retrieve()
					.body(TourApiResponse.class);
			
			if (sidoResponse != null && sidoResponse.getResponse().getBody().getItems().getItem() != null) {
				for (TourApiResponse.Item sido : sidoResponse.getResponse().getBody().getItems().getItem()) {
					attractionMapper.upsertSido(sido);
					
					URI gugunUri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaCode2")
							.queryParam("serviceKey", targetEncodedKey)
							.queryParam("areaCode", sido.getCode())
							.queryParam("numOfRows", 100)
							.queryParam("MobileOS", "ETC")
							.queryParam("MobileApp", "TripPick")
							.queryParam("_type", "json")
							.build(true)
							.toUri();
					
					TourApiResponse gugunResponse = restClient.get()
							.uri(gugunUri)
							.retrieve()
							.body(TourApiResponse.class);
					
					if (gugunResponse != null && gugunResponse.getResponse().getBody().getItems().getItem() != null) {
						for (TourApiResponse.Item gugun : gugunResponse.getResponse().getBody().getItems().getItem()) {
							attractionMapper.upsertGugun(sido.getCode(), gugun);
						}
					}
					Thread.sleep(100);
				}
			}
		} catch (Exception e) {
			log.error("지역 코드 동기화 중 에러 발생: {}", e.getMessage());
		}
	}
	
	public void syncContentTypes() {
		int[] codes = {12, 14, 15, 25, 28, 32, 38, 39};
		String[] names = {"관광지", "문화시설", "행사/공연/축제", "여행코스", "레포츠", "숙박", "쇼핑", "음식점"};
		try {
			for (int i = 0; i < codes.length; i++) {
				TourApiResponse.Item item = new TourApiResponse.Item();
				item.setCode(codes[i]);
				item.setName(names[i]);
				attractionMapper.upsertContentType(item);
			}
		} catch (Exception e) {
			log.error("콘텐츠 타입 동기화 중 에러 발생: {}", e.getMessage());
		}
	}
}