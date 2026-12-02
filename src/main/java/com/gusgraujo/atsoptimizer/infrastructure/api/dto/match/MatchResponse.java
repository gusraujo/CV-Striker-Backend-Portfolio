package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record MatchResponse(
        int overallScore,
        int atsScore,
        CategoryScoreResponse skills,
        CategoryScoreResponse experience,
        CategoryScoreResponse education,
        CategoryScoreResponse languages,
        CategoryScoreResponse mustHave,
        List<String> dealBreakers,
        List<String> suggestions,
        String verdict,
        List<String> keywordGaps,
        int parseabilityScore,
        int completenessScore,
        ContentQualityResponse contentQuality,
        SeniorityMatchResponse seniorityMatch,
        SemanticMatchResponse semanticMatch,
        ScoreBreakdownResponse scoreBreakdown,
        List<String> scoreDrivers,
        List<String> blockingReasons,
        int analysisConfidence,
        List<ImprovementOpportunityResponse> improvementOpportunities,
        String executiveDiagnosis,
        String recruiterSummary,
        String atsReading,
        RagMetadataResponse ragMetadata
) {
    public MatchResponse(
            int overallScore,
            int atsScore,
            CategoryScoreResponse skills,
            CategoryScoreResponse experience,
            CategoryScoreResponse education,
            CategoryScoreResponse languages,
            CategoryScoreResponse mustHave,
            List<String> dealBreakers,
            List<String> suggestions,
            String verdict,
            List<String> keywordGaps,
            int parseabilityScore,
            int completenessScore,
            ContentQualityResponse contentQuality,
            SeniorityMatchResponse seniorityMatch,
            SemanticMatchResponse semanticMatch,
            ScoreBreakdownResponse scoreBreakdown,
            List<String> scoreDrivers,
            List<String> blockingReasons,
            int analysisConfidence,
            List<ImprovementOpportunityResponse> improvementOpportunities,
            String executiveDiagnosis,
            String recruiterSummary,
            String atsReading
    ) {
        this(overallScore, atsScore, skills, experience, education, languages, mustHave,
                dealBreakers, suggestions, verdict, keywordGaps, parseabilityScore, completenessScore,
                contentQuality, seniorityMatch, semanticMatch, scoreBreakdown, scoreDrivers,
                blockingReasons, analysisConfidence, improvementOpportunities, executiveDiagnosis,
                recruiterSummary, atsReading, new RagMetadataResponse(false, List.of(), List.of(), 0, 0, ""));
    }
}
