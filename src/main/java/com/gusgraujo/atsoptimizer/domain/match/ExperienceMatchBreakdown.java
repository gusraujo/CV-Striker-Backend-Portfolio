package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExperienceMatchBreakdown(
        String role,
        String company,
        String impactLevel,
        String relevanceToJob,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> whatToImprove,
        String suggestedRewrite
) {
    public ExperienceMatchBreakdown {
        role = role == null ? "" : role;
        company = company == null ? "" : company;
        impactLevel = (impactLevel == null || impactLevel.isBlank()) ? "MEDIO" : impactLevel;
        relevanceToJob = relevanceToJob == null ? "" : relevanceToJob;
        whatToImprove = whatToImprove == null ? List.of() : List.copyOf(whatToImprove);
        suggestedRewrite = suggestedRewrite == null ? "" : suggestedRewrite;
    }
}
