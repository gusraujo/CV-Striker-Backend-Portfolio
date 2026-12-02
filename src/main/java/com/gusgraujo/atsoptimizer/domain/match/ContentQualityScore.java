package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ContentQualityScore(
        int score,
        boolean hasQuantifiedAchievements,
        boolean usesActionVerbs,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> improvements
) {
    public ContentQualityScore {
        improvements = improvements == null ? List.of() : List.copyOf(improvements);
    }
}
