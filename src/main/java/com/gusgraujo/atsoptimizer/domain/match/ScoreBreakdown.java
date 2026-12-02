package com.gusgraujo.atsoptimizer.domain.match;

import java.util.List;

public record ScoreBreakdown(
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
) {
    public ScoreBreakdown {
        matchedKeywords = matchedKeywords == null ? List.of() : List.copyOf(matchedKeywords);
        missingKeywords = missingKeywords == null ? List.of() : List.copyOf(missingKeywords);
        extractedTechSkills = extractedTechSkills == null ? List.of() : List.copyOf(extractedTechSkills);
        extractedSoftSkills = extractedSoftSkills == null ? List.of() : List.copyOf(extractedSoftSkills);
        achievementExamples = achievementExamples == null ? List.of() : List.copyOf(achievementExamples);
        missingActionVerbExamples = missingActionVerbExamples == null ? List.of() : List.copyOf(missingActionVerbExamples);
        detectedSections = detectedSections == null ? List.of() : List.copyOf(detectedSections);
        missingSections = missingSections == null ? List.of() : List.copyOf(missingSections);
        weakSections = weakSections == null ? List.of() : List.copyOf(weakSections);
    }
}
