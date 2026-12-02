package com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits;

import jakarta.validation.constraints.NotBlank;

public record PurchaseCreditsRequest(
        @NotBlank String packageId,
        @NotBlank String successUrl,
        @NotBlank String cancelUrl
) {}
