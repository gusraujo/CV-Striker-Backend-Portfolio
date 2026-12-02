package com.gusgraujo.atsoptimizer.infrastructure.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.exception.SchemaSerializationException;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.StructuredPrompt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@Profile("local")
public class OllamaAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaAiClient.class);

    private final WebClient webClient;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OllamaAiClient(@Qualifier("ollamaWebClient") WebClient webClient,
                          @Value("${ollama.model:llama3.2:latest}") String model) {
        this.webClient = webClient;
        this.model = model;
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
                ),
                "response_format", Map.of("type", "json_object"),
                "stream", false
        );

        try {
            log.debug("Ollama call: model={}, type={}", model, promptType);
            long start = System.currentTimeMillis();

            String result = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), response ->
                            response.bodyToMono(String.class)
                                    .map(body -> new AiServiceException(model, promptType,
                                            response.statusCode().value(),
                                            "Ollama error: " + body, null)))
                    .bodyToMono(Map.class)
                    .map(this::extractText)
                    .block();

            log.debug("Ollama response: type={}, elapsed={}ms", promptType, System.currentTimeMillis() - start);
            return result;

        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new AiServiceException(model, promptType, null,
                    "Unexpected error calling Ollama: " + e.getMessage(), e);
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
                ),
                "stream", false
        );
        try {
            return webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .map(this::extractText)
                    .block();
        } catch (Exception e) {
            throw new AiServiceException(model, "text-improvement", null,
                    "Unexpected error calling Ollama: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<String, Object> response) {
        var choices = (List<Map<String, Object>>) response.get("choices");
        var message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }
}
