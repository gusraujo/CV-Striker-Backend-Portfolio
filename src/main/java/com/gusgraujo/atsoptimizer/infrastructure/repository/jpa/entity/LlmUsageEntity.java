package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
    name = "llm_usage",
    indexes = {
        @Index(name = "idx_llm_usage_created",      columnList = "createdAt"),
        @Index(name = "idx_llm_usage_model",         columnList = "model,createdAt"),
        @Index(name = "idx_llm_usage_type",          columnList = "promptType,createdAt"),
        @Index(name = "idx_llm_usage_provider_time", columnList = "provider,createdAt")
    }
)
public class LlmUsageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Modelo LLM utilizado (ex: gemini-2.5-flash). */
    @Column(nullable = false, length = 120)
    private String model;

    /** Tipo de prompt / use case (ex: MatchAnalysisPrompt). */
    @Column(nullable = false, length = 120)
    private String promptType;

    @Column(nullable = false)
    private int promptTokens;

    @Column(nullable = false)
    private int completionTokens;

    @Column(nullable = false)
    private int totalTokens;

    @Column(nullable = false)
    private long durationMs;

    @Column(nullable = false)
    private boolean success;

    @CreationTimestamp
    private Instant createdAt;

    // ── Campos adicionados em V27 ────────────────────────────────

    /** Provedor da IA (ex: "google", "openai"). Sempre preenchido. */
    @Column(length = 60)
    private String provider;

    /** user_id do principal que disparou a chamada, quando disponível. */
    @Column(length = 255)
    private String userId;

    /** Tipo da entidade processada (ex: "resume", "match_record"). */
    @Column(length = 80)
    private String entityType;

    /** ID da entidade processada. */
    @Column(length = 255)
    private String entityId;

    /** Tipo de erro em chamadas falhas (ex: "CIRCUIT_OPEN", "HTTP_429"). */
    @Column(length = 120)
    private String errorType;

    /**
     * Custo estimado em USD com base no modelo e tokens utilizados.
     * Calculado pelo backend no momento do registro.
     */
    @Column(precision = 10, scale = 6)
    private BigDecimal estimatedCostUsd;

    /** X-Request-Id da requisição HTTP que originou a chamada. Permite correlação com match_records. */
    @Column(length = 64)
    private String requestId;

    public LlmUsageEntity() {}

    public LlmUsageEntity(String model, String promptType,
                          int promptTokens, int completionTokens, int totalTokens,
                          long durationMs, boolean success) {
        this.model            = model;
        this.promptType       = promptType;
        this.promptTokens     = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens      = totalTokens;
        this.durationMs       = durationMs;
        this.success          = success;
    }
}
