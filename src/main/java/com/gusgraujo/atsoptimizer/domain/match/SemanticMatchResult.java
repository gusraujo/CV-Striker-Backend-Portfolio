package com.gusgraujo.atsoptimizer.domain.match;

import java.util.List;

public record SemanticMatchResult(
        double skillsSemanticScore,
        double experienceSemanticScore,
        double educationSemanticScore,
        List<SemanticSkillMatch> matchedSkills,
        List<String> unmatchedRequiredSkills,
        List<String> unmatchedNiceToHave
) {
    public SemanticMatchResult {
        matchedSkills = matchedSkills == null ? List.of() : List.copyOf(matchedSkills);
        unmatchedRequiredSkills = unmatchedRequiredSkills == null ? List.of() : List.copyOf(unmatchedRequiredSkills);
        unmatchedNiceToHave = unmatchedNiceToHave == null ? List.of() : List.copyOf(unmatchedNiceToHave);
    }
}
