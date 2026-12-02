package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.Size;

import java.util.List;

public record SkillsRequest(

        @Size(max = 100)
        List<@Size(max = 100) String> technical,

        @Size(max = 100)
        List<@Size(max = 100) String> soft
) {
}