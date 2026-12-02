package com.gusgraujo.atsoptimizer.domain.linkedin;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LinkedInAnalysisResult(
        // ── Scores ──────────────────────────────────────────────────────────
        int overallScore,
        int discoverabilityScore,
        int positioningScore,
        int completenessScore,

        // ── Análise por seção ────────────────────────────────────────────────
        String headlineAnalysis,
        String aboutAnalysis,
        String experienceAnalysis,
        String skillsAnalysis,

        // ── Recomendações ────────────────────────────────────────────────────
        List<String> strengths,
        @JsonProperty("weaknesses")
        List<String> weaknesses,
        List<String> priorityActions,
        List<String> keywordGaps,

        // ── Reescritas ───────────────────────────────────────────────────────
        String rewrittenHeadline,
        String rewrittenAbout,
        List<String> rewrittenExperienceBullets,
        List<String> recommendedSkills,
        String recruiterSummary,

        // ── Análise profunda — nullable, compatível com dados antigos ────────
        @JsonProperty("careerProgressionAnalysis")
        String careerProgressionAnalysis,

        @JsonProperty("narrativeConsistency")
        String narrativeConsistency,

        @JsonProperty("targetRoleSignal")
        String targetRoleSignal,

        @JsonProperty("senioritySignals")
        List<String> senioritySignals,

        @JsonProperty("authorityIndicators")
        List<String> authorityIndicators,

        @JsonProperty("experienceBreakdown")
        List<ExperienceBreakdown> experienceBreakdown
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExperienceBreakdown(
            String company,
            String role,
            String seniorityPerceived,
            String impactLevel,
            boolean hasMetrics,
            List<String> improvements,
            String rewrittenSummary
    ) {}
}
