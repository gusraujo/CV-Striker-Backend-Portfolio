package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.gusgraujo.atsoptimizer.application.port.EmbeddingPort;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "ats.embeddings.provider", havingValue = "gemini")
public class GeminiEmbeddingAdapter implements EmbeddingPort {

    private static final Logger log = LoggerFactory.getLogger(GeminiEmbeddingAdapter.class);
    private static final String EMBEDDING_MODEL = "gemini-embedding-001";

    private final WebClient webClient;
    private final MetricsService metricsService;

    public GeminiEmbeddingAdapter(
            @Qualifier("geminiNativeWebClient") WebClient webClient,
            MetricsService metricsService) {
        this.webClient = webClient;
        this.metricsService = metricsService;
    }

    @Override
    public String modelId() {
        return "gemini:" + EMBEDDING_MODEL;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Double> embed(String text) {
        Map<String, Object> request = Map.of(
                "content", Map.of(
                        "parts", List.of(Map.of("text", text))
                )
        );

        long start = System.currentTimeMillis();
        Map<String, Object> rawResponse = webClient.post()
                .uri("/models/" + EMBEDDING_MODEL + ":embedContent")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(r -> (Map<String, Object>) r)
                .block();
        long elapsed = System.currentTimeMillis() - start;

        log.info("AI usage: model={} type=Embedding elapsed={}ms", EMBEDDING_MODEL, elapsed);
        metricsService.recordAiCall(EMBEDDING_MODEL, "Embedding", true);
        metricsService.recordAiCallDuration(EMBEDDING_MODEL, "Embedding", elapsed);

        return extractEmbedding(rawResponse);
    }

    @SuppressWarnings("unchecked")
    private List<Double> extractEmbedding(Map<String, Object> response) {
        var embeddingObj = (Map<String, Object>) response.get("embedding");
        return (List<Double>) embeddingObj.get("values");
    }
}
