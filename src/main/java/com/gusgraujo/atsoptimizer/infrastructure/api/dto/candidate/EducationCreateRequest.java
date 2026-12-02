package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.Size;

public record EducationCreateRequest(

        @Size(max = 200)
        String institution,

        @Size(max = 150)
        String degree,

        @Size(max = 150)
        String fieldOfStudy,

        String startMonth,

        String startYear,

        String endMonth,

        String endYear
) {}
