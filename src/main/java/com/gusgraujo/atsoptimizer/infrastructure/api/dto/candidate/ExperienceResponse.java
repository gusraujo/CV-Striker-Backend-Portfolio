package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import java.util.List;

public record ExperienceResponse(

        String company,
        String role,
        String startMonth,
        String startYear,
        String endMonth,
        String endYear,
        List<String> description,
        List<String> technologies

) {
}