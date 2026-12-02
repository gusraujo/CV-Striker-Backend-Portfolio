package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record SemanticMatchResponse(
        double skillsSemanticScore,
        double experienceSemanticScore,
        double educationSemanticScore,
        List<SemanticSkillMatchResponse> matchedSkills,
        List<String> unmatchedRequiredSkills,
        List<String> unmatchedNiceToHave
) {}
