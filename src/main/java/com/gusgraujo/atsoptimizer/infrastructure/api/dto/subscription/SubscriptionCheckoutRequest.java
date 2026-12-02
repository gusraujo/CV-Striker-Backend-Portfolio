package com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription;

import jakarta.validation.constraints.NotBlank;

public record SubscriptionCheckoutRequest(
        @NotBlank String successUrl,
        @NotBlank String cancelUrl
) {}
