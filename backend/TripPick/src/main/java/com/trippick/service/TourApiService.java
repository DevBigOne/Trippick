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
	// 한국관광공사_국문 관광정보 서비스_GW 오픈 API
	// TourAPI 4.0 (KorService2) 사용
	// https://www.data.go.kr/tcs/dss/selectApiDataDetailView.do?publicDataPk=15101578#/
	
	private final AttractionMapper attractionMapper;
	private final PlatformTransactionManager transactionManager;
	
	@Value("${tour.api.key}")
	private String serviceKey;
	
	@Value("${tour.api.url}")
	private String baseUrl;
	
	private String encodedKey;
	private RestClient restClient;
	// 트랜잭션 템플릿
	private TransactionTemplate transactionTemplate;
	
	@PostConstruct
	public void init() {
		// Decoding 키를 받아서 코드에서 직접 인코딩 (한국관광공사_국문 관광정보 서비스_GW 매뉴얼 준수)
		this.encodedKey = URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);
		this.restClient = RestClient.create();
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}
	
	
	// 공공데이터 동기화
	public void fetchAndSaveAttractions() {
		// 선행 처리: 지역 코드 동기화
		syncAreaCodes();
		// 선행 처리: 콘텐츠 타입 동기화
		syncContentTypes();
		
		log.info("공공데이터 동기화 시작...");
		
		int pageNo = 1;			// 현재 페이지 번호
		int numOfRows = 1000;	// 한 페이지에 가져올 개수
		int totalCount = 0;		// 전체 데이터 개수
		
		while (true) {
			try {
				URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaBasedList2")
						.queryParam("serviceKey", encodedKey)
						.queryParam("numOfRows", numOfRows)
						.queryParam("pageNo", pageNo)
						.queryParam("MobileOS", "ETC")
						.queryParam("MobileApp", "TripPick")
						.queryParam("_type", "json")
						.build(true)
						.toUri();
				
				if (pageNo == 1) {
					log.info("생성된 요청 URL: {}", uri);
				}
				log.info("API 요청 중... (Page: {})", pageNo);
				
				// API 호출
				TourApiResponse response = restClient.get()
						.uri(uri)
						.retrieve()
						.body(TourApiResponse.class);
				
				// 데이터 확인 및 저장
				if (response != null && response.getResponse().getBody().getItems().getItem() != null) {
					
					if (pageNo == 1) {
						totalCount = response.getResponse().getBody().getTotalCount();
						log.info("전체 데이터 개수: {}개)", totalCount);
					}
					
					List<TourApiResponse.Item> items = response.getResponse().getBody().getItems().getItem();

                    // TransactionTemplate을 사용하여 1000개의 저장을 하나의 트랜잭션으로 묶음
                    // 커넥션을 1번만 열고 닫으므로 'CannotGetJdbcConnectionException' 방지
                    transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                        @Override
                        protected void doInTransactionWithoutResult(TransactionStatus status) {
                            for (TourApiResponse.Item item : items) {
                                try {
                                	// DB 저장
                                    // 이 루프 안의 모든 DB 작업은 하나의 커넥션을 공유함
                                    attractionMapper.upsertAttraction(item);
                                } catch (Exception e) {
                                    log.error("데이터 저장 실패 (Title: {}): {}", item.getTitle(), e.getMessage());
                                }
                            }
                        }
                    });
					
					log.info("{}페이지 저장 완료 ({}개)", pageNo, response.getResponse().getBody().getItems().getItem().size());
					
					// 종료 조건: 가져온 데이터 수가 요청한 데이터 수보다 적을 때만 마지막 페이지
					if (response.getResponse().getBody().getItems().getItem().size() < numOfRows) {
						log.info("마지막 페이지 ");
						break;
					}
					
					pageNo++;
					
					// API 서버 과부하 방지를 위해 0.5초 대기
					Thread.sleep(500);
					
				} else {
					log.warn("데이터가 없거나 응답이 비어있습니다. 동기화 종료.");
					break;
				}			
				
			} catch (Exception e) {
				log.error("동기화 중 에러 발생 (Page: {}): {}", pageNo, e.getMessage());
				break;
			}
		}
		
		log.info("공공데이터 동기화가 완료되었습니다.");
	}
	
	
	// 지역 코드 동기화 (시도 -> 구군 순서)
	public void syncAreaCodes() {
		log.info("지역 코드(시도/구군) 동기화 시작...");
		
		try {
			// 시도(sido) 목록 가져오기
			URI sidoUri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaCode2")
					.queryParam("serviceKey", encodedKey)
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
					try {
						// 시도 DB 저장
						attractionMapper.upsertSido(sido);
						log.info("시도 저장: {} ({})", sido.getName(), sido.getCode());
					} catch (Exception e) {
						log.error("시도 저장 실패 (Code: {}): {}", sido.getCode(), e.getMessage());
						continue;
					}
					
					// 해당 시도의 구군(gugun) 목록 가져오기
					URI gugunUri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/areaCode2")
							.queryParam("serviceKey", encodedKey)
							.queryParam("areaCode", sido.getCode())
							.queryParam("numOfRows", 100)
							.queryParam("MobileOS", "ETC")
							.queryParam("MobileApp", "TripPick")
							.queryParam("_type", "json")
							.build(true)
							.toUri();
					
					try {
						TourApiResponse gugunResponse = restClient.get()
								.uri(gugunUri)
								.retrieve()
								.body(TourApiResponse.class);
						
						if (gugunResponse != null && gugunResponse.getResponse().getBody().getItems().getItem() != null) {
							for (TourApiResponse.Item gugun : gugunResponse.getResponse().getBody().getItems().getItem()) {
								// 구군 DB 저장
								attractionMapper.upsertGugun(sido.getCode(), gugun);
							}
						}
						
						Thread.sleep(100);	// 서버 과부화 방지
					} catch (Exception e) {
						log.error("구군 가져오기 실패 (Sido: {}): {}", sido.getName(), e.getMessage());
					}
				}
			}
			
			log.info("지역 코드 동기화 완료.");
			
		} catch (Exception e) {
			log.error("지역 코드 동기화 중 에러 발생: {}", e.getMessage());
		}
	}
	
	
	public void syncContentTypes() {
		log.info("콘텐츠 타입 동기화 시작...");
		
		// TourAPI 4.3 표준 ContentTypeId (총 8개)
		// 12:관광지, 14:문화시설, 15:행사/공연/축제, 25:여행코스, 28:레포츠, 32:숙박, 38:쇼핑, 39:음식점
		int[] codes = {12, 14, 15, 25, 28, 32, 38, 39};
		String[] names = {"관광지", "문화시설", "행사/공연/축제", "여행코스", "레포츠", "숙박", "쇼핑", "음식점"};
		
		try {
			for (int i = 0; i < codes.length; i++) {
				// Mapper가 TourApiResponse.Item을 요구하므로 빈 객체를 만들어 값만 채워줍니다
				TourApiResponse.Item item = new TourApiResponse.Item();
				item.setCode(codes[i]);
				item.setName(names[i]);
				
				try {	
					// DB 저장 (Upsert)
					attractionMapper.upsertContentType(item);
					log.info("콘텐츠 타입 저장: {} ({})", item.getName(), item.getCode());
				} catch (Exception e) {
					log.error("콘텐츠 타입 저장 실패 (Code: {}): {}", item.getCode(), e.getMessage());
				}
			}
			
			log.info("콘텐츠 타입 동기화 완료.");
			
		} catch (Exception e) {
			log.error("콘텐츠 타입 동기화 중 에러 발생: {}", e.getMessage());
		}
	}
}
