package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

public record SemanticSkillMatchResponse(
        String cvSkill,
        String jobRequirement,
        double similarity,
        boolean isExactMatch
) {}
