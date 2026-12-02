package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResumeTranslationRequest(
        @NotBlank
        @Pattern(regexp = "EN|ES", message = "targetLanguage must be EN or ES")
        String targetLanguage,
        boolean regenerate
) {}
