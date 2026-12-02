package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import java.util.List;

public record CompanyDto(
        String name,
        String industry,
        String companySize,
        String companyStage,
        List<String> cultureKeywords,
        List<String> coreValues,
        List<String> techStack,
        String productType
) {
    public CompanyDto {
        cultureKeywords = cultureKeywords == null ? List.of() : List.copyOf(cultureKeywords);
        coreValues = coreValues == null ? List.of() : List.copyOf(coreValues);
        techStack = techStack == null ? List.of() : List.copyOf(techStack);
    }
}