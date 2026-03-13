package com.codereview.service;

import com.codereview.config.OpenAIConfig;
import com.codereview.model.ReviewRequest;
import com.codereview.model.ReviewResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class AIReviewService {

    private static final Logger logger = LoggerFactory.getLogger(AIReviewService.class);

    private static final String SYSTEM_PROMPT =
        "You are an expert software engineer and code reviewer. Review the provided code and give structured feedback covering: " +
        "1) Security Issues 2) Performance Issues 3) Code Quality & Best Practices 4) Suggested Improvements with code examples. " +
        "Be specific and actionable.";

    private final RestTemplate restTemplate;
    private final OpenAIConfig openAIConfig;
    private final ObjectMapper objectMapper;

    public AIReviewService(RestTemplate restTemplate, OpenAIConfig openAIConfig) {
        this.restTemplate = restTemplate;
        this.openAIConfig = openAIConfig;
        this.objectMapper = new ObjectMapper();
    }

    public ReviewResponse reviewCode(ReviewRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            String userMessage = buildUserMessage(request.getCode(), request.getLanguage());
            String requestBody = buildRequestBody(userMessage);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAIConfig.getApiKey());

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            logger.info("Sending code review request for language: {}", request.getLanguage());

            ResponseEntity<String> response = restTemplate.postForEntity(
                openAIConfig.getApiUrl(), entity, String.class
            );

            String reviewText = extractReviewFromResponse(response.getBody());
            long processingTime = System.currentTimeMillis() - startTime;

            logger.info("Code review completed in {}ms", processingTime);
            return ReviewResponse.success(reviewText, request.getLanguage(), processingTime);

        } catch (HttpClientErrorException e) {
            logger.error("OpenAI client error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode().value() == 401) {
                return ReviewResponse.error("Invalid OpenAI API key. Please check your OPENAI_API_KEY environment variable.");
            } else if (e.getStatusCode().value() == 429) {
                return ReviewResponse.error("OpenAI rate limit exceeded. Please wait a moment and try again.");
            }
            return ReviewResponse.error("API request failed: " + e.getMessage());

        } catch (HttpServerErrorException e) {
            logger.error("OpenAI server error: {}", e.getStatusCode());
            return ReviewResponse.error("OpenAI service is temporarily unavailable. Please try again later.");

        } catch (Exception e) {
            logger.error("Unexpected error during code review", e);
            return ReviewResponse.error("An unexpected error occurred: " + e.getMessage());
        }
    }

    private String buildUserMessage(String code, String language) {
        return String.format(
            "Please review the following %s code:\n\n```%s\n%s\n```",
            language, language.toLowerCase(), code
        );
    }

    private String buildRequestBody(String userMessage) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", openAIConfig.getModel());
        root.put("max_tokens", 2000);
        root.put("temperature", 0.3);

        ArrayNode messages = root.putArray("messages");

        ObjectNode systemMsg = messages.addObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", SYSTEM_PROMPT);

        ObjectNode userMsg = messages.addObject();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);

        return objectMapper.writeValueAsString(root);
    }

    private String extractReviewFromResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.path("choices");

        if (choices.isEmpty()) {
            throw new RuntimeException("No choices returned from OpenAI API");
        }

        return choices.get(0)
            .path("message")
            .path("content")
            .asText();
    }
}
