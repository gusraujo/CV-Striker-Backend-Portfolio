package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.Size;

import java.util.List;

public record ExperienceCreateRequest(

        @Size(max = 150)
        String company,

        @Size(max = 150)
        String role,

        String startMonth,

        String startYear,

        String endMonth,

        String endYear,

        @Size(max = 50)
        List<@Size(max = 1000) String> description,

        @Size(max = 50)
        List<@Size(max = 100) String> technologies
) {
    public ExperienceCreateRequest {
        description = description != null ? description : List.of();
        technologies = technologies != null ? technologies : List.of();
    }
}
