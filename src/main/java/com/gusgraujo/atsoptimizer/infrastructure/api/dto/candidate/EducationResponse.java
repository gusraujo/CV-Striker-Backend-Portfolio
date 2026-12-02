package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

public record EducationResponse(

        String institution,
        String degree,
        String fieldOfStudy,
        String startMonth,
        String startYear,
        String endMonth,
        String endYear

) {
}