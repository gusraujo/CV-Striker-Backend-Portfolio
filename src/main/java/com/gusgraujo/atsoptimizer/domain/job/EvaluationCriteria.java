package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EvaluationCriteria(
        List<String> mustHave,
        List<String> strongPlus,
        List<String> dealBreakers
) {
    public EvaluationCriteria {
        mustHave = mustHave == null ? List.of() : List.copyOf(mustHave);
        strongPlus = strongPlus == null ? List.of() : List.copyOf(strongPlus);
        dealBreakers = dealBreakers == null ? List.of() : List.copyOf(dealBreakers);
    }
}
