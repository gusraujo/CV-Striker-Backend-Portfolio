package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiOptimizeResumeResponse(
        @JsonProperty("request_id") String requestId,
        AiAnalysisResponse analysis,
        AiOptimizationResponse optimization,
        @JsonProperty("optimized_resume_text") String optimizedResumeText,
        List<String> recommendations
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiAnalysisResponse(
            @JsonProperty("request_id") String requestId,
            @JsonProperty("missing_keywords") List<String> missingKeywords,
            List<String> strengths,
            List<String> gaps,
            @JsonProperty("rag_context_used") boolean ragContextUsed
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiOptimizationResponse(
            List<AiOptimizedSection> sections,
            List<AiGap> gaps,
            List<AiRecommendation> recommendations,
            @JsonProperty("rag_context_used") boolean ragContextUsed,
            @JsonProperty("llm_repair_attempted") boolean llmRepairAttempted
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiOptimizedSection(
            String section,
            String original,
            String optimized
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiGap(
            String keyword,
            String category,
            String suggestion
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiRecommendation(
            String title,
            String description,
            int priority,
            String category
    ) {}
}
