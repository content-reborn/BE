package org.vnptai.contentreborn.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key:}")
    private String apiKey;

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    public Map<String, Integer> generateMetrics(String title, String content, Integer currentLikes) {
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("Gemini API key not configured, using random metrics");
            return generateRandomMetrics(currentLikes);
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            String prompt = String.format("""
                Bạn là chuyên gia phân tích mạng xã hội. Dựa vào bài viết dưới đây, hãy ước tính các chỉ số tương tác hợp lý.
                
                Tiêu đề: %s
                Nội dung: %s
                Số likes hiện tại: %d
                
                Hãy trả về JSON với format chính xác như sau (chỉ trả về JSON, không có text khác):
                {"numComments": <số>, "numShares": <số>, "numInteractions": <số>, "numViews": <số>}
                
                Lưu ý:
                - numComments thường bằng 5-15%% số likes
                - numShares thường bằng 1-5%% số likes  
                - numViews thường gấp 10-50 lần số likes
                - numInteractions = likes + comments + shares
                """,
                    title != null ? title.substring(0, Math.min(title.length(), 200)) : "",
                    content != null ? content.substring(0, Math.min(content.length(), 500)) : "",
                    currentLikes != null ? currentLikes : 0
            );

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.7,
                            "maxOutputTokens", 200
                    )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = GEMINI_API_URL + "?key=" + apiKey;
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseGeminiResponse(response.getBody(), currentLikes);
            }
        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage());
        }

        return generateRandomMetrics(currentLikes);
    }

    private Map<String, Integer> parseGeminiResponse(String responseBody, Integer currentLikes) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            // Extract JSON from response
            int start = text.indexOf("{");
            int end = text.lastIndexOf("}") + 1;
            if (start >= 0 && end > start) {
                String jsonStr = text.substring(start, end);
                JsonNode metricsNode = objectMapper.readTree(jsonStr);

                Map<String, Integer> metrics = new HashMap<>();
                metrics.put("numComments", metricsNode.path("numComments").asInt(0));
                metrics.put("numShares", metricsNode.path("numShares").asInt(0));
                metrics.put("numInteractions", metricsNode.path("numInteractions").asInt(0));
                metrics.put("numViews", metricsNode.path("numViews").asInt(0));
                return metrics;
            }
        } catch (Exception e) {
            log.error("Error parsing Gemini response: {}", e.getMessage());
        }

        return generateRandomMetrics(currentLikes);
    }

    private Map<String, Integer> generateRandomMetrics(Integer currentLikes) {
        int likes = currentLikes != null ? currentLikes : (int) (Math.random() * 1000);

        int comments = (int) (likes * (0.05 + Math.random() * 0.10)); // 5-15% of likes
        int shares = (int) (likes * (0.01 + Math.random() * 0.04));   // 1-5% of likes
        int views = (int) (likes * (10 + Math.random() * 40));        // 10-50x likes
        int interactions = likes + comments + shares;

        Map<String, Integer> metrics = new HashMap<>();
        metrics.put("numComments", comments);
        metrics.put("numShares", shares);
        metrics.put("numInteractions", interactions);
        metrics.put("numViews", views);
        return metrics;
    }
}


