package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProjectRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @Size(max = 2000)
        String description,

        @Size(max = 50)
        List<@Size(max = 100) String> technologies
) {
    public ProjectRequest {
        description = description != null ? description : "";
        technologies = technologies != null ? technologies : List.of();
    }
}
