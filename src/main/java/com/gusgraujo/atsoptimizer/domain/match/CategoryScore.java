package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoryScore(
        int score,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> matched,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> missing
) {
    public CategoryScore {
        matched = matched == null ? List.of() : List.copyOf(matched);
        missing = missing == null ? List.of() : List.copyOf(missing);
    }
}