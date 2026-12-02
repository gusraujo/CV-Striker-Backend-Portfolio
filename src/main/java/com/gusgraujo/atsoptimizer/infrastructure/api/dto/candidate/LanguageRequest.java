package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LanguageRequest(
        @NotBlank @Size(max = 80) String name,
        @Size(max = 50) String level
) {}
