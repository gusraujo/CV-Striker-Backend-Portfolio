package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.*;

import java.util.List;

public record ExperienceRequest(

        @Size(max = 150)
        String company,

        @Size(max = 150)
        String role,

        @Size(max = 20)
        String startMonth,

        @Size(max = 10)
        String startYear,

        @Size(max = 20)
        String endMonth,

        @Size(max = 10)
        String endYear,

        @NotNull
        @Size(max = 50)
        List<@Size(max = 1000) String> description,

        @NotNull
        @Size(max = 50)
        List<@Size(max = 100) String> technologies
) {
}
