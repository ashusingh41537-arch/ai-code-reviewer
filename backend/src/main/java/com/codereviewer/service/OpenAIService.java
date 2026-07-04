package com.codereviewer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Wraps calls to the OpenAI Chat Completions API and prompts the model to
 * return a strict JSON payload describing a full code review:
 * bugs, security issues, complexity, best practices and a refactor.
 */
@Slf4j
@Service
public class OpenAIService {

    @Value("${app.openai.api-key}")
    private String apiKey;

    @Value("${app.openai.api-url}")
    private String apiUrl;

    @Value("${app.openai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    private static final String SYSTEM_PROMPT = """
            You are an expert senior Java engineer performing an automated code review.
            You will be given a snippet of Java source code (potentially a full class).
            Analyze it thoroughly and respond with ONLY a single valid JSON object
            (no markdown fences, no commentary) with EXACTLY this shape:

            {
              "summary": "2-4 sentence overall summary of the code quality",
              "complexityScore": <integer 1-10, 10 = very complex>,
              "qualityScore": <integer 1-10, 10 = excellent quality>,
              "bugs": [
                {"title": "", "description": "", "severity": "LOW|MEDIUM|HIGH|CRITICAL", "line": <int or null>, "suggestion": ""}
              ],
              "securityIssues": [
                {"title": "", "description": "", "severity": "LOW|MEDIUM|HIGH|CRITICAL", "line": <int or null>, "suggestion": ""}
              ],
              "bestPractices": ["short actionable tip", "..."],
              "refactoredCode": "the improved, refactored version of the full code as a single string with real newline characters"
            }

            Rules:
            - If there are no bugs or no security issues, return an empty array for that field.
            - Always populate refactoredCode with a working, improved version of the input, fixing the bugs you found and applying best practices (null-safety, resource management, naming, SOLID, modern Java 21 idioms where sensible).
            - Be specific and reference line numbers when possible.
            - Output must be valid JSON — escape newlines inside strings properly.
            """;

    public ReviewResult reviewCode(String code, String language) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is not configured on the server.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.2,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content",
                                "Language: " + language + "\n\nReview this code:\n\n" + code)
                )
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        Map<?, ?> response;
        try {
            response = restTemplate.postForObject(apiUrl, entity, Map.class);
        } catch (Exception e) {
            log.error("OpenAI API call failed", e);
            throw new IllegalStateException("Failed to reach the AI review service: " + e.getMessage());
        }

        String content = extractContent(response);
        return parseReviewJson(content);
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<?, ?> response) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            throw new IllegalStateException("Unexpected response format from AI service");
        }
    }

    private ReviewResult parseReviewJson(String json) {
        try {
            JsonNode root = mapper.readTree(json);

            ReviewResult result = new ReviewResult();
            result.summary = root.path("summary").asText("");
            result.complexityScore = root.path("complexityScore").asInt(5);
            result.qualityScore = root.path("qualityScore").asInt(5);
            result.refactoredCode = root.path("refactoredCode").asText("");

            result.bugsJson = toArrayJson(root.path("bugs"));
            result.securityIssuesJson = toArrayJson(root.path("securityIssues"));
            result.bestPracticesJson = toArrayJson(root.path("bestPractices"));

            return result;
        } catch (Exception e) {
            log.error("Failed to parse AI response as JSON: {}", json, e);
            throw new IllegalStateException("The AI service returned an unexpected response. Please try again.");
        }
    }

    private String toArrayJson(JsonNode node) {
        ArrayNode arr = node.isArray() ? (ArrayNode) node : mapper.createArrayNode();
        return arr.toString();
    }

    public static class ReviewResult {
        public String summary;
        public Integer complexityScore;
        public Integer qualityScore;
        public String bugsJson;
        public String securityIssuesJson;
        public String bestPracticesJson;
        public String refactoredCode;
    }
}
