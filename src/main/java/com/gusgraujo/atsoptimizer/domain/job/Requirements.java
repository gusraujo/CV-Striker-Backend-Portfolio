package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Requirements(
        List<String> responsibilities,
        List<String> requiredSkills,
        List<String> niceToHaveSkills,
        List<String> technologies,
        List<String> educationRequirements,
        List<String> languages,
        List<ExperienceRequirement> experienceRequirements
) {
    public Requirements {
        responsibilities = responsibilities == null ? List.of() : List.copyOf(responsibilities);
        requiredSkills = requiredSkills == null ? List.of() : List.copyOf(requiredSkills);
        niceToHaveSkills = niceToHaveSkills == null ? List.of() : List.copyOf(niceToHaveSkills);
        technologies = technologies == null ? List.of() : List.copyOf(technologies);
        educationRequirements = educationRequirements == null ? List.of() : List.copyOf(educationRequirements);
        languages = languages == null ? List.of() : List.copyOf(languages);
        experienceRequirements = experienceRequirements == null ? List.of() : List.copyOf(experienceRequirements);
    }
}
