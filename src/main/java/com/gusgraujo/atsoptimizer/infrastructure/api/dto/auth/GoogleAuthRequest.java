package com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record GoogleAuthRequest(
        @NotBlank(message = "idToken é obrigatório")
        String idToken
) {}
