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
        sb.append("        { \"name\": \"장소명(정확하게)\", \"address\": \"xx구 xx동\", \"memo\": \"추천 이유\" }\n");
        sb.append("      ]\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n");
        sb.append("하루에 3~4곳 정도 추천해줘.");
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
                        Map.of("role", "system", "content", "You are a helpful travel planner. Output JSON only."),
                        Map.of("role", "user", "content", prompt)),
                "temperature", 0.7);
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
                // DB 검색 (이름으로 유사도 검색)
                // Keyword는 공백 제거 등을 통해 정확도 높일 수 있음
                String keyword = place.getName().split("\\(")[0].trim(); // "오설록(제주)" -> "오설록"
                List<AttractionResponse> found = attractionMapper.searchAttractionsByName(keyword);

                if (found != null && !found.isEmpty()) {
                    AttractionResponse dbPlace = found.get(0);
                    place.setContentId(dbPlace.getNo());
                    place.setContentTypeId(dbPlace.getContentTypeId());
                    place.setLatitude(dbPlace.getLatitude());
                    place.setLongitude(dbPlace.getLongitude());
                    place.setImageUrl(dbPlace.getFirstImage1());
                    // 주소도 DB값으로 업데이트 (선택 사항)
                    place.setAddress(dbPlace.getAddr1());
                }
            }
        }
    }
}
