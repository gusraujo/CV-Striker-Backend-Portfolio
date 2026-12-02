package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CvProfileRankRequest(
    @NotBlank @Size(max = 15000) String jobDescription
) {}
