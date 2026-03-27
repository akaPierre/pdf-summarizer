package com.summaryai.pdfsummarizer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class OpenAiService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    @Value("${openai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String summarize(String text) {

        String truncatedText = truncateText(text, 12000);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", """
                                        You are an assistant specialized in summarizing texts.
                                        Generate a clear, objective, and well-structured summary in English.
                                        Focus on key ideas and avoid unnecessary details.
                                        """
                        ),
                        Map.of(
                                "role", "user",
                                "content", "Please summarize the following text:\n\n" + truncatedText
                        )
                ),
                "max_tokens", 1000,
                "temperature", 0.3
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(apiUrl, request, Map.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("OpenAI API returned status: " + response.getStatusCode());
            }

            Map<String, Object> body = response.getBody();

            if (body == null || !body.containsKey("choices")) {
                throw new RuntimeException("Invalid response from OpenAI API.");
            }

            List<?> choices = (List<?>) body.get("choices");

            if (choices.isEmpty()) {
                throw new RuntimeException("No choices returned from OpenAI API.");
            }

            Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");

            if (message == null || !message.containsKey("content")) {
                throw new RuntimeException("Invalid message format from OpenAI API.");
            }

            return message.get("content").toString().trim();

        } catch (Exception e) {
            throw new RuntimeException("Error calling OpenAI API: " + e.getMessage(), e);
        }
    }

    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }
}