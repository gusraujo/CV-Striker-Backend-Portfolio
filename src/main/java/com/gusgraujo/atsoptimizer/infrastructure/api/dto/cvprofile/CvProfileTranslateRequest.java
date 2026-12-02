package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CvProfileTranslateRequest(
    @NotBlank @Size(max = 60) String name,
    @NotBlank @Pattern(regexp = "EN|ES", message = "targetLang must be EN or ES") String targetLang
) {}
