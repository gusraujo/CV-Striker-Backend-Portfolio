package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.*;

public record EducationRequest(

        @Size(max = 200)
        String institution,

        @Size(max = 150)
        String degree,

        @Size(max = 150)
        String fieldOfStudy,

        @Size(max = 20)
        String startMonth,

        @Size(max = 10)
        String startYear,

        @Size(max = 20)
        String endMonth,

        @Size(max = 10)
        String endYear
) {}
