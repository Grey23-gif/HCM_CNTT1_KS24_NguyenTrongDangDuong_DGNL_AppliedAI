package vn.rikkei.jobmatch.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.rikkei.jobmatch.common.BusinessException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class LlmClient {

    private final ObjectMapper mapper;
    private final HttpClient http;
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final int timeoutSeconds;

    public LlmClient(
            ObjectMapper mapper,
            @Value("${llm.base-url}") String baseUrl,
            @Value("${llm.api-key}") String apiKey,
            @Value("${llm.model}") String model,
            @Value("${llm.timeout-seconds}") int timeoutSeconds) {

        this.mapper = mapper;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutSeconds = timeoutSeconds;

        this.http = HttpClient.newBuilder()
                .connectTimeout(
                        Duration.ofSeconds(timeoutSeconds))
                .build();
    }

    public String getModel() {
        return model;
    }

    public String complete(
            String systemPrompt,
            String userPrompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw unavailable();
        }

        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "temperature", 0.2,
                    "messages", List.of(
                            Map.of(
                                    "role", "system",
                                    "content", systemPrompt),
                            Map.of(
                                    "role", "user",
                                    "content", userPrompt)
                    )
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            baseUrl.replaceAll("/+$", "")
                                    + "/chat/completions"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(body),
                            StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = http.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(
                            StandardCharsets.UTF_8));

            if (response.statusCode() == 429) {

                long delay = 1;

                try {
                    delay = Long.parseLong(
                            response.headers()
                                    .firstValue("Retry-After")
                                    .orElse("1"));
                } catch (NumberFormatException ignored) {
                    delay = 1;
                }

                delay = Math.max(0, Math.min(delay, 3));

                Thread.sleep(delay * 1000);

                response = http.send(
                        request,
                        HttpResponse.BodyHandlers.ofString(
                                StandardCharsets.UTF_8));
            }

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {
                throw unavailable();
            }

            try {
                return mapper.readTree(response.body())
                        .path("choices")
                        .path(0)
                        .path("message")
                        .path("content")
                        .asText("");
            } catch (Exception e) {
                return "";
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable();

        } catch (BusinessException e) {
            throw e;

        } catch (Exception e) {
            throw unavailable();
        }
    }

    private BusinessException unavailable() {
        return new BusinessException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "AI_UNAVAILABLE",
                "Dịch vụ AI tạm thời không phản hồi");
    }
}