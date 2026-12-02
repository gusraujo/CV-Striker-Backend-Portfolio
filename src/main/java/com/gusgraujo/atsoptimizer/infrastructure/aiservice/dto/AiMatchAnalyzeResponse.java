package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiMatchAnalyzeResponse(
        @JsonProperty("request_id") String requestId,
        @JsonProperty("match_score") AiMatchScore matchScore,
        List<String> strengths,
        List<String> gaps,
        @JsonProperty("missing_keywords") List<String> missingKeywords,
        List<String> recommendations,
        @JsonProperty("executive_diagnosis") String executiveDiagnosis,
        @JsonProperty("verdict_explanation") String verdictExplanation,
        @JsonProperty("recruiter_summary") String recruiterSummary,
        @JsonProperty("ats_reading") String atsReading,
        @JsonProperty("category_scores") AiCategoryScores categoryScores,
        @JsonProperty("rag_used") Boolean ragUsed,
        @JsonProperty("rag_collections") List<String> ragCollections,
        @JsonProperty("rag_sources") List<String> ragSources,
        @JsonProperty("retrieved_sources") List<String> retrievedSources,
        @JsonProperty("retrieved_chunks") Integer retrievedChunks,
        @JsonProperty("retrieval_latency_ms") Long retrievalLatencyMs,
        @JsonProperty("embedding_model") String embeddingModel
) {
    public AiMatchAnalyzeResponse(
            String requestId,
            AiMatchScore matchScore,
            List<String> strengths,
            List<String> gaps,
            List<String> missingKeywords,
            List<String> recommendations,
            String executiveDiagnosis,
            String verdictExplanation,
            String recruiterSummary,
            String atsReading,
            AiCategoryScores categoryScores
    ) {
        this(requestId, matchScore, strengths, gaps, missingKeywords, recommendations,
                executiveDiagnosis, verdictExplanation, recruiterSummary, atsReading, categoryScores,
                null, null, null, null, null, null, null);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiMatchScore(
            double value,
            int percentage,
            String label
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiCategoryScores(
            AiCategoryScore skills,
            AiCategoryScore experience,
            AiCategoryScore education,
            AiCategoryScore languages,
            @JsonProperty("must_have") AiCategoryScore mustHave
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiCategoryScore(
            int score,
            List<String> matched,
            List<String> missing
    ) {}
}
