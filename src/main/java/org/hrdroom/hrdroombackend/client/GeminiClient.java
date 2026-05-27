package org.hrdroom.hrdroombackend.client;

import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
public class GeminiClient {

    private final RestClient restClient;
    private final WebClient geminiWebClient;

    @Value("${gemini.api-key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    @Value("${gemini.base-url}")
    private String baseUrl;

    public GeminiClient(RestClient restClient,
                        @Qualifier("geminiWebClient") WebClient geminiWebClient) {
        this.restClient = restClient;
        this.geminiWebClient = geminiWebClient;
    }

    public String generateSql(String question, String schemaPrompt) {
        String prompt = schemaPrompt.replace("{question}", question);
        return callGemini(prompt, 0.0).strip()
                .replaceAll("^```sql\\s*", "")
                .replaceAll("^```\\s*", "")
                .replaceAll("```\\s*$", "")
                .strip();
    }

    public String summarize(String question, List<Map<String, Object>> rows) {
        return callGemini(summarizePrompt(question, rows), 0.2).strip();
    }

    public Flux<String> streamSummarize(String question, List<Map<String, Object>> rows) {
        String prompt = summarizePrompt(question, rows);
        Map<String, Object> body = buildBody(prompt, 0.2);

        return geminiWebClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/models/{model}:streamGenerateContent")
                        .queryParam("alt", "sse")
                        .queryParam("key", apiKey)
                        .build(model))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(Map.class)
                .mapNotNull(this::extractTextOrNull)
                .filter(text -> !text.isEmpty())
                .onErrorResume(ex -> {
                    log.error("Gemini streaming call failed", ex);
                    return Flux.error(new BadRequestException(
                            "AI streaming service unavailable: " + ex.getMessage()));
                });
    }

    private String summarizePrompt(String question, List<Map<String, Object>> rows) {
        return """
                You are summarizing query results for a teacher.
                Question: %s
                Rows (JSON-like): %s
                Write a short, plain-language answer in at most 3 sentences.
                Highlight at-risk students or trends if visible. Do not invent data not in the rows.
                If rows is empty, say so plainly.
                """.formatted(question, rows.toString());
    }

    private String callGemini(String prompt, double temperature) {
        String url = "%s/models/%s:generateContent?key=%s".formatted(baseUrl, model, apiKey);

        try {
            Map<?, ?> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildBody(prompt, temperature))
                    .retrieve()
                    .body(Map.class);

            return extractText(response);
        } catch (RestClientException e) {
            log.error("Gemini API call failed", e);
            throw new BadRequestException("AI service unavailable: " + e.getMessage());
        }
    }

    private Map<String, Object> buildBody(String prompt, double temperature) {
        return Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                        "temperature", temperature,
                        "maxOutputTokens", 1024
                )
        );
    }

    @SuppressWarnings("unchecked")
    private String extractTextOrNull(Map<?, ?> chunk) {
        if (chunk == null) return null;
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) chunk.get("candidates");
        if (candidates == null || candidates.isEmpty()) return null;
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        if (content == null) return null;
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        if (parts == null || parts.isEmpty()) return null;
        Object text = parts.get(0).get("text");
        return text == null ? null : text.toString();
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<?, ?> response) {
        if (response == null) {
            throw new BadRequestException("AI service returned empty response");
        }
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new BadRequestException("AI service returned no candidates");
        }
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        if (content == null) {
            throw new BadRequestException("AI service returned no content");
        }
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        if (parts == null || parts.isEmpty()) {
            throw new BadRequestException("AI service returned no parts");
        }
        Object text = parts.get(0).get("text");
        if (text == null) {
            throw new BadRequestException("AI service returned no text");
        }
        return text.toString();
    }
}
