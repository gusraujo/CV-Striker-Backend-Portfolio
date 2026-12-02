package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MatchPreviewRequest(
        String resumeId,
        @NotBlank @Size(max = 15_000, message = "Job description must not exceed 15000 characters") String jobDescription
) {}
