package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MatchResult(
        int overallScore,
        int atsScore,
        CategoryScore skills,
        CategoryScore experience,
        CategoryScore education,
        CategoryScore languages,
        CategoryScore mustHave,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> dealBreakers,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> suggestions,
        String verdict,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> keywordGaps,
        int parseabilityScore,
        int completenessScore,
        ContentQualityScore contentQuality,
        SeniorityMatchScore seniorityMatch,
        SemanticMatchResult semanticMatch,
        ScoreBreakdown scoreBreakdown,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> scoreDrivers,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> blockingReasons,
        int analysisConfidence,
        List<ImprovementOpportunity> improvementOpportunities,
        String executiveDiagnosis,
        String recruiterSummary,
        String atsReading,
        RagMetadata ragMetadata
) {
    public MatchResult(
            int overallScore,
            int atsScore,
            CategoryScore skills,
            CategoryScore experience,
            CategoryScore education,
            CategoryScore languages,
            CategoryScore mustHave,
            List<String> dealBreakers,
            List<String> suggestions,
            String verdict,
            List<String> keywordGaps,
            int parseabilityScore,
            int completenessScore,
            ContentQualityScore contentQuality,
            SeniorityMatchScore seniorityMatch,
            SemanticMatchResult semanticMatch,
            ScoreBreakdown scoreBreakdown,
            List<String> scoreDrivers,
            List<String> blockingReasons,
            int analysisConfidence,
            List<ImprovementOpportunity> improvementOpportunities,
            String executiveDiagnosis,
            String recruiterSummary,
            String atsReading
    ) {
        this(overallScore, atsScore, skills, experience, education, languages, mustHave,
                dealBreakers, suggestions, verdict, keywordGaps, parseabilityScore, completenessScore,
                contentQuality, seniorityMatch, semanticMatch, scoreBreakdown, scoreDrivers,
                blockingReasons, analysisConfidence, improvementOpportunities, executiveDiagnosis,
                recruiterSummary, atsReading, RagMetadata.empty());
    }

    public MatchResult {
        dealBreakers = dealBreakers == null ? List.of() : List.copyOf(dealBreakers);
        suggestions = suggestions == null ? List.of() : List.copyOf(suggestions);
        verdict = verdict == null ? "" : verdict;
        keywordGaps = keywordGaps == null ? List.of() : List.copyOf(keywordGaps);
        scoreDrivers = scoreDrivers == null ? List.of() : List.copyOf(scoreDrivers);
        blockingReasons = blockingReasons == null ? List.of() : List.copyOf(blockingReasons);
        improvementOpportunities = improvementOpportunities == null ? List.of() : List.copyOf(improvementOpportunities);
        executiveDiagnosis = executiveDiagnosis == null ? "" : executiveDiagnosis;
        recruiterSummary = recruiterSummary == null ? "" : recruiterSummary;
        atsReading = atsReading == null ? "" : atsReading;
        ragMetadata = ragMetadata == null ? RagMetadata.empty() : ragMetadata;
    }
}
