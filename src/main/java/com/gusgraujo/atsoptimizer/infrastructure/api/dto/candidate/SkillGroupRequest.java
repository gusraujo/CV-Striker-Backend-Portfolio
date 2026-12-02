package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SkillGroupRequest(

        @NotBlank
        @Size(max = 36)
        String id,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 100)
        List<@Size(max = 100) String> skills

) {}
