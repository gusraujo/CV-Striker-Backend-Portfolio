package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import java.util.List;

public record SkillsResponse(

        List<String> technical,
        List<String> soft

) {
}
