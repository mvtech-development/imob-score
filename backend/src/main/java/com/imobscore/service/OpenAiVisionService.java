package com.imobscore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class OpenAiVisionService {

    @Value("${openai.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> extractFromImage(byte[] imageBytes, String prompt) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("raw", "OpenAI key not configured. OCR skipped.");

        if (apiKey == null || apiKey.isBlank()) {
            return fallback;
        }

        try {
            String base64 = java.util.Base64.getEncoder().encodeToString(imageBytes);
            Map<String, Object> body = new HashMap<>();
            body.put("model", "gpt-4.1-mini");
            body.put("input", java.util.List.of(Map.of(
                    "role", "user",
                    "content", java.util.List.of(
                            Map.of("type", "input_text", "text", prompt + " Return JSON only."),
                            Map.of("type", "input_image", "image_url", "data:image/jpeg;base64," + base64)
                    )
            )));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            ResponseEntity<String> response = restTemplate.exchange(
                    "https://api.openai.com/v1/responses",
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            String text = root.path("output").get(0).path("content").get(0).path("text").asText("{}");
            JsonNode extracted = objectMapper.readTree(text);
            return objectMapper.convertValue(extracted, Map.class);
        } catch (Exception e) {
            fallback.put("raw", "OCR error: " + e.getMessage());
            return fallback;
        }
    }
}
