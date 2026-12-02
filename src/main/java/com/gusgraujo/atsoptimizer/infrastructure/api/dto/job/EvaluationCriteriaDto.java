package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import java.util.List;

public record EvaluationCriteriaDto(
        List<String> mustHave,
        List<String> strongPlus,
        List<String> dealBreakers
) {
    public EvaluationCriteriaDto {
        mustHave = mustHave == null ? List.of() : List.copyOf(mustHave);
        strongPlus = strongPlus == null ? List.of() : List.copyOf(strongPlus);
        dealBreakers = dealBreakers == null ? List.of() : List.copyOf(dealBreakers);
    }
}
