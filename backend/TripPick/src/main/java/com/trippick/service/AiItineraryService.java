package com.trippick.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trippick.dto.request.AiItineraryRequest;
import com.trippick.dto.response.AiItineraryResponse;
import com.trippick.dto.response.AttractionResponse;
import com.trippick.mapper.AttractionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiItineraryService {

    private final AttractionMapper attractionMapper;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model}")
    private String modelName;

    // API Key 동적 설정을 위한 Setter
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    // AI 여행 코스 생성 (Hybrid Search)
    public AiItineraryResponse generateItinerary(AiItineraryRequest request) {
        try {
            // 프롬프트 구성
            String prompt = buildPrompt(request);

            // GMS API 호출
            String jsonResponse = callGmsApi(prompt);

            // 응답 파싱
            // GMS 응답 구조에서 content(JSON string)만 추출하는 로직 필요
            // 여기서는 callGmsApi가 content 내용만 리턴한다고 가정하거나, 파싱 로직 포함

            // GMS Full Response 파싱
            Map<String, Object> responseMap = objectMapper.readValue(jsonResponse, Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");

            // Markdown 코드 블록 제거 (```json ... ```)
            content = cleanJsonString(content);

            // 최종 DTO 변환
            AiItineraryResponse itinerary = objectMapper.readValue(content, AiItineraryResponse.class);

            // DB 매핑 (Hybrid Search)
            mapPlacesToDatabase(itinerary);

            return itinerary;

        } catch (Exception e) {
            log.error("AI Generation Error", e);
            throw new RuntimeException("AI 여행 코스 생성 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    private String buildPrompt(AiItineraryRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("너는 전문 여행 플래너야. 사용자의 입력에 맞춰 최적의 여행 계획을 JSON으로 짜줘.\n");
        sb.append("입력 조건:\n");
        sb.append("- 여행지: ").append(request.getDestination()).append("\n");
        sb.append("- 기간: ").append(request.getDuration()).append("일\n");
        sb.append("- 동행: ").append(request.getCompanions()).append("\n");
        sb.append("- 스타일: ").append(String.join(", ", request.getStyle())).append("\n");
        sb.append("\n");
        sb.append("반드시 아래 JSON 포맷을 엄격하게 지켜줘. 설명은 필요없어.\n");
        sb.append("{\n");
        sb.append("  \"title\": \"여행 제목\",\n");
        sb.append("  \"description\": \"한줄 설명\",\n");
        sb.append("  \"days\": [\n");
        sb.append("    {\n");
        sb.append("      \"dayNumber\": 1,\n");
        sb.append("      \"title\": \"1일차 테마\",\n");
        sb.append("      \"places\": [\n");
        sb.append("        {\n");
        sb.append("           \"name\": \"장소명(수식어 뺀 핵심 명칭만)\",\n");
        sb.append("           \"address\": \"시/군/구 포함 주소\",\n");
        sb.append("           \"memo\": \"추천 이유\",\n");
        sb.append("           \"latitude\": 33.450701, // 대략적인 위도 (필수)\n");
        sb.append("           \"longitude\": 126.570667, // 대략적인 경도 (필수)\n");
        sb.append("           \"overview\": \"장소에 대한 간단한 설명(100자 이내)\"\n");
        sb.append("        }\n");
        sb.append("      ]\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n");
        sb.append("하루에 3~4곳 정도 추천해줘. 위도/경도는 구글맵 기준 대략적인 값이라도 꼭 넣어줘.");
        return sb.toString();
    }

    private String callGmsApi(String prompt) throws Exception {
        URL url = new URL(baseUrl + "/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setDoOutput(true);

        // JSON Request Body 생성 (간단히 문자열로 처리)
        // 실제로는 별도 Request DTO를 쓰거나 Map을 쓰는게 안전함
        Map<String, Object> payload = Map.of(
                "model", modelName,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a helpful travel planner. Output JSON only. Ensure valid JSON without markdown code blocks."),
                        Map.of("role", "user", "content", prompt)));
        String requestBody = objectMapper.writeValueAsString(payload);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int status = conn.getResponseCode();
        InputStream stream = (status > 299) ? conn.getErrorStream() : conn.getInputStream();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    private String cleanJsonString(String content) {
        if (content.startsWith("```json")) {
            content = content.replace("```json", "");
        } else if (content.startsWith("```")) {
            content = content.replace("```", "");
        }
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3);
        }
        return content.trim();
    }

    private void mapPlacesToDatabase(AiItineraryResponse itinerary) {
        if (itinerary.getDays() == null)
            return;

        for (AiItineraryResponse.DailyPlan day : itinerary.getDays()) {
            if (day.getPlaces() == null)
                continue;

            for (AiItineraryResponse.AiPlace place : day.getPlaces()) {
                // 1. DB 검색 (이름으로 유사도 검색)
                String keyword = place.getName().split("\\(")[0].trim(); // "오설록(제주)" -> "오설록"
                List<AttractionResponse> found = attractionMapper.searchAttractionsByName(keyword);

                if (found != null && !found.isEmpty()) {
                    // 2-A. 기존 장소 존재 -> 매핑
                    AttractionResponse dbPlace = found.get(0);
                    place.setContentId(dbPlace.getNo()); // 우리 DB의 PK (attraction_id)
                    place.setContentTypeId(dbPlace.getContentTypeId());
                    place.setLatitude(dbPlace.getLatitude());
                    place.setLongitude(dbPlace.getLongitude());
                    place.setImageUrl(dbPlace.getFirstImage1());
                    place.setAddress(dbPlace.getAddr1());
                } else {
                    // 2-B. 신규 장소 -> DB 등록 (Auto-Registration)
                    Map<String, Object> newPlaceParams = new java.util.HashMap<>();
                    newPlaceParams.put("title", place.getName());
                    newPlaceParams.put("contentTypeId", 12); // 기본값 관광지
                    newPlaceParams.put("addr1", place.getAddress() != null ? place.getAddress() : "주소 미상");
                    newPlaceParams.put("latitude", place.getLatitude() != 0 ? place.getLatitude() : 33.450701);
                    newPlaceParams.put("longitude", place.getLongitude() != 0 ? place.getLongitude() : 126.570667);
                    newPlaceParams.put("overview", place.getName() + " (AI 추천 장소)");
                    newPlaceParams.put("firstImage", ""); // 이미지는 없음
                    newPlaceParams.put("contentId", null); // 외부 API 연동 ID 없음 (NULL 허용)

                    try {
                        attractionMapper.insertAiAttraction(newPlaceParams);
                        // 생성된 PK (no) 가져오기 - MyBatis/Driver 버전에 따라 BigInteger, Long 등으로 반환될 수 있음
                        Object noObj = newPlaceParams.get("no");
                        Integer generatedId = null;
                        if (noObj instanceof Number) {
                            generatedId = ((Number) noObj).intValue();
                        }

                        if (generatedId != null) {
                            // FK 연결을 위해 DTO에 설정
                            place.setContentId(generatedId);
                            place.setContentTypeId(12);
                        } else {
                            log.error("AI 장소 등록 후 ID 반환 실패: " + place.getName());
                            // Fallback logic if needed
                        }
                    } catch (Exception e) {
                        log.error("AI 장소 자동 등록 실패: " + place.getName(), e);
                        // 실패 시 0으로 남겨두면 저장 시 에러 발생 (NOT NULL 제약)
                        // 실패하더라도 리턴은 해야 함 -> 에러 전파? or Skip?
                        // 여기선 일단 진행
                    }
                }
            }
        }
    }
}
