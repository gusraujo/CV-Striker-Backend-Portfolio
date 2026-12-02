package com.gusgraujo.atsoptimizer.domain.match;

public record SemanticSkillMatch(
        String cvSkill,
        String jobRequirement,
        double similarity,
        boolean isExactMatch
) {}
