package com.gusgraujo.atsoptimizer.infrastructure.ai;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.LlmUsageJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LlmUsageEntity;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Registra cada chamada LLM no banco para dashboards de custo e rastreabilidade.
 *
 * Responsabilidade: persistência durável, consultável via SQL/Grafana.
 * NÃO registra métricas Micrometer — isso é responsabilidade do MetricsService.
 */
@Service
@RequiredArgsConstructor
public class LlmUsageService {

    private static final Logger log = LoggerFactory.getLogger(LlmUsageService.class);

    // Preços aproximados Gemini Flash (USD por milhão de tokens, 2025-2026)
    private static final BigDecimal COST_PER_M_INPUT  = new BigDecimal("0.075");
    private static final BigDecimal COST_PER_M_OUTPUT = new BigDecimal("0.300");
    private static final BigDecimal ONE_MILLION       = new BigDecimal("1000000");

    private final LlmUsageJpaRepository repository;

    /**
     * Registra chamada com contexto mínimo (compatibilidade com callers existentes).
     * Provider e custo estimado são derivados automaticamente.
     */
    @Async
    public void record(String model, String promptType,
                       int promptTokens, int completionTokens, int totalTokens,
                       long durationMs, boolean success) {
        record(model, promptType, promptTokens, completionTokens, totalTokens,
               durationMs, success, null, null, null, null);
    }

    /**
     * Registra chamada com contexto completo.
     *
     * @param errorType  tipo do erro se success=false (ex: "CIRCUIT_OPEN", "HTTP_429")
     * @param userId     user_id do principal que disparou a chamada, se disponível
     * @param entityType tipo da entidade processada (ex: "resume", "match_record")
     * @param entityId   id da entidade processada
     */
    @Async
    public void record(String model, String promptType,
                       int promptTokens, int completionTokens, int totalTokens,
                       long durationMs, boolean success,
                       String errorType, String userId, String entityType, String entityId) {
        try {
            var entity = new LlmUsageEntity(
                    model, promptType,
                    promptTokens, completionTokens, totalTokens,
                    durationMs, success);

            entity.setProvider(deriveProvider(model));
            entity.setErrorType(errorType);
            entity.setUserId(userId);
            entity.setEntityType(entityType);
            entity.setEntityId(entityId);
            entity.setEstimatedCostUsd(estimateCost(promptTokens, completionTokens));
            entity.setRequestId(MDC.get("requestId"));

            repository.save(entity);
        } catch (Exception e) {
            log.warn("Failed to persist llm_usage: model={} type={} error={}", model, promptType, e.getMessage());
        }
    }

    private String deriveProvider(String model) {
        if (model == null) return "unknown";
        String m = model.toLowerCase();
        if (m.startsWith("gemini") || m.startsWith("google")) return "google";
        if (m.startsWith("gpt") || m.startsWith("o1") || m.startsWith("o3")) return "openai";
        if (m.startsWith("claude")) return "anthropic";
        return "unknown";
    }

    /**
     * Custo estimado em USD usando preços Gemini Flash.
     * Retorna null se tokens = 0 (falha antes de consumir tokens).
     */
    private BigDecimal estimateCost(int promptTokens, int completionTokens) {
        if (promptTokens == 0 && completionTokens == 0) return null;
        BigDecimal inputCost  = COST_PER_M_INPUT .multiply(BigDecimal.valueOf(promptTokens))    .divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        BigDecimal outputCost = COST_PER_M_OUTPUT.multiply(BigDecimal.valueOf(completionTokens)).divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        return inputCost.add(outputCost);
    }
}
