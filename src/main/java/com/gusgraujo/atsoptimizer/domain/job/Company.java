package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Company(
        String name,
        String industry,
        String companySize,
        String companyStage,
        List<String> cultureKeywords,
        List<String> coreValues,
        List<String> techStack,
        String productType
) {
    public Company {
        cultureKeywords = cultureKeywords == null ? List.of() : List.copyOf(cultureKeywords);
        coreValues = coreValues == null ? List.of() : List.copyOf(coreValues);
        techStack = techStack == null ? List.of() : List.copyOf(techStack);
    }
}
