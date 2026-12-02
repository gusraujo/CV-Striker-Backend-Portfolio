package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import java.util.List;

public record CvProfileRankResult(
    String cvProfileId,
    String name,
    String targetRole,
    int score,
    List<String> matchedKeywords,
    List<String> missingKeywords,
    boolean boostApplied,
    String explanation,
    boolean archived,
    boolean isOutdated
) {
    public CvProfileRankResult(
        String cvProfileId,
        String name,
        String targetRole,
        int score,
        List<String> matchedKeywords,
        List<String> missingKeywords,
        boolean boostApplied,
        String explanation
    ) {
        this(cvProfileId, name, targetRole, score, matchedKeywords, missingKeywords, boostApplied, explanation, false, false);
    }
}
