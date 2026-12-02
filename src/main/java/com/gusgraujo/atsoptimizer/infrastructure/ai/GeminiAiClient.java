package com.gusgraujo.atsoptimizer.infrastructure.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.exception.SchemaSerializationException;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.StructuredPrompt;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import org.slf4j.MDC;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@Profile({"default", "prod", "staging"})
public class GeminiAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiClient.class);

    private final WebClient webClient;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CircuitBreaker circuitBreaker;
    private final MetricsService metricsService;
    private final LlmUsageService llmUsageService;

    public GeminiAiClient(
            @Qualifier("geminiWebClient") WebClient webClient,
            @Value("${gemini.model}") String model,
            CircuitBreakerRegistry circuitBreakerRegistry,
            MetricsService metricsService,
            LlmUsageService llmUsageService) {
        this.webClient = webClient;
        this.model = model;
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("gemini");
        this.metricsService = metricsService;
        this.llmUsageService = llmUsageService;
    }

    @Override
    public String executeStructured(String input, StructuredPrompt prompt) {
        String promptType = prompt.getClass().getSimpleName();
        String schemaJson;
        try {
            schemaJson = objectMapper.writeValueAsString(prompt.schema());
        } catch (JsonProcessingException e) {
            throw new SchemaSerializationException(prompt.schema().getClass().getSimpleName(), "JSON", e);
        }

        String userMessage = prompt.userPrompt(input)
                + "\n\nYou MUST return a JSON object that exactly matches this JSON Schema:\n" + schemaJson;

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "temperature", 0,
                "messages", List.of(
                        Map.of("role", "system", "content", prompt.enrichedSystemPrompt()),
                        Map.of("role", "user", "content", userMessage)
                )
        );

        try {
            return CircuitBreaker.decorateSupplier(circuitBreaker, () -> callAi(requestBody, promptType)).get();
        } catch (io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
            throw new AiServiceException(model, promptType, null, "Circuit breaker open", e);
        }
    }

    @Override
    public String executeText(String systemPrompt, String userContent) {
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "temperature", 0.3,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userContent)
                )
        );
        try {
            return CircuitBreaker.decorateSupplier(circuitBreaker, () -> callAi(requestBody, "text-improvement")).get();
        } catch (io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
            throw new AiServiceException(model, "text-improvement", null, "Circuit breaker open", e);
        }
    }

    @SuppressWarnings("unchecked")
    private String callAi(Map<String, Object> requestBody, String promptType) {
        try {
            log.debug("Gemini call: model={}, type={}", model, promptType);
            long start = System.currentTimeMillis();

            Map<String, Object> rawResponse = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), response ->
                            response.bodyToMono(String.class)
                                    .map(body -> new AiServiceException(model, promptType,
                                            response.statusCode().value(),
                                            "Client error: " + body, null)))
                    .onStatus(status -> status.is5xxServerError(), response ->
                            response.bodyToMono(String.class)
                                    .map(body -> new AiServiceException(model, promptType,
                                            response.statusCode().value(),
                                            "Gemini error: " + body, null)))
                    .bodyToMono(Map.class)
                    .map(r -> (Map<String, Object>) r)
                    .retryWhen(Retry.backoff(2, Duration.ofSeconds(5))
                            .filter(e -> e instanceof reactor.netty.http.client.PrematureCloseException
                                    || e instanceof java.net.SocketTimeoutException
                                    || e instanceof java.io.IOException)
                            .doBeforeRetry(sig -> log.warn("Gemini retry #{} after transient error: {}",
                                    sig.totalRetries() + 1, sig.failure().getMessage())))
                    .block(Duration.ofSeconds(300));

            long elapsed = System.currentTimeMillis() - start;

            int promptTokens = 0, completionTokens = 0, totalTokens = 0;
            if (rawResponse != null && rawResponse.get("usage") instanceof Map<?, ?> usage) {
                promptTokens = toInt(usage.get("prompt_tokens"));
                completionTokens = toInt(usage.get("completion_tokens"));
                totalTokens = toInt(usage.get("total_tokens"));
            }

            log.info("Gemini usage: model={} type={} prompt_tokens={} completion_tokens={} total_tokens={} elapsed={}ms",
                    model, promptType, promptTokens, completionTokens, totalTokens, elapsed);

            metricsService.recordAiCall(model, promptType, true);
            metricsService.recordAiCallDuration(model, promptType, elapsed);
            metricsService.recordAiTokens(model, promptType, promptTokens, completionTokens);

            String userId = MDC.get("userId");
            String entityType = MDC.get("llmEntityType");
            String entityId = MDC.get("llmEntityId");
            llmUsageService.record(model, promptType, promptTokens, completionTokens, totalTokens,
                    elapsed, true, null, userId, entityType, entityId);

            return extractText(rawResponse);

        } catch (AiServiceException e) {
            log.error("Gemini error: model={}, type={}, status={}", model, promptType, e.getHttpStatus());
            metricsService.recordAiCall(model, promptType, false);
            String userId = MDC.get("userId");
            llmUsageService.record(model, promptType, 0, 0, 0, 0, false,
                    "HTTP_" + (e.getHttpStatus() != null ? e.getHttpStatus() : "ERR"), userId, null, null);
            throw e;
        } catch (Exception e) {
            log.error("Gemini unexpected error: model={}, type={}, error={}", model, promptType, e.getMessage());
            metricsService.recordAiCall(model, promptType, false);
            llmUsageService.record(model, promptType, 0, 0, 0, 0, false,
                    "UNEXPECTED", MDC.get("userId"), null, null);
            throw new AiServiceException(model, promptType, null,
                    "Unexpected error calling Gemini: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<String, Object> rawResponse) {
        var choices = (List<Map<String, Object>>) rawResponse.get("choices");
        var message = (Map<String, Object>) choices.get(0).get("message");
        String content = (String) message.get("content");
        return stripMarkdownCodeFence(content);
    }

    private String stripMarkdownCodeFence(String content) {
        if (content == null) return null;
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            int newline = trimmed.indexOf('\n');
            if (newline == -1) return content; // fence malformada — devolve original para erro legível
            int start = newline + 1;
            int end = trimmed.lastIndexOf("```");
            if (end > start) return trimmed.substring(start, end).trim();
        }
        return content;
    }

    private static int toInt(Object value) {
        if (value instanceof Number n) return n.intValue();
        return 0;
    }
}
