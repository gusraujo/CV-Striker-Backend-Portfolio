package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record ContentQualityResponse(
        int score,
        boolean hasQuantifiedAchievements,
        boolean usesActionVerbs,
        List<String> improvements
) {}
