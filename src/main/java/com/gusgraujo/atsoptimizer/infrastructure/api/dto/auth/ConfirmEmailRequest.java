package com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ConfirmEmailRequest(
        @NotBlank String token
) {}
