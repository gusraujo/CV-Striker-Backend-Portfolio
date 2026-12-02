package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record ScoreBreakdownResponse(
        int atsScore,
        int qualityScore,
        int experienceScore,
        int keywordsFound,
        int totalKeywords,
        List<String> matchedKeywords,
        List<String> missingKeywords,
        double achievementRatio,
        double actionVerbRatio,
        int parseabilityScore,
        int completenessScore,
        String seniorityAlignment,
        int totalExperienceMonths,
        int requiredExperienceMonths,
        List<String> extractedTechSkills,
        List<String> extractedSoftSkills,
        double penaltyFactor,
        String penaltyReason,
        List<String> achievementExamples,
        List<String> missingActionVerbExamples,
        List<String> detectedSections,
        List<String> missingSections,
        List<String> weakSections
) {}
