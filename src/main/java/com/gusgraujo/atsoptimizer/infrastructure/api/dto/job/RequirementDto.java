package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import java.util.List;

public record RequirementDto(
        List<String> responsibilities,
        List<String> requiredSkills,
        List<String> niceToHaveSkills,
        List<String> technologies,
        List<String> educationRequirements,
        List<String> languages,
        List<ExperienceRequirementDto> experienceRequirements
) {
    public RequirementDto {
        responsibilities = responsibilities == null ? List.of() : List.copyOf(responsibilities);
        requiredSkills = requiredSkills == null ? List.of() : List.copyOf(requiredSkills);
        niceToHaveSkills = niceToHaveSkills == null ? List.of() : List.copyOf(niceToHaveSkills);
        technologies = technologies == null ? List.of() : List.copyOf(technologies);
        educationRequirements = educationRequirements == null ? List.of() : List.copyOf(educationRequirements);
        languages = languages == null ? List.of() : List.copyOf(languages);
        experienceRequirements = experienceRequirements == null ? List.of() : List.copyOf(experienceRequirements);
    }
}
