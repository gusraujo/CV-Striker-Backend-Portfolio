package com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record PurchaseCustomCreditsRequest(
        @Min(1) @Max(200) int creditsAmount,
        @NotBlank String successUrl,
        @NotBlank String cancelUrl
) {}
