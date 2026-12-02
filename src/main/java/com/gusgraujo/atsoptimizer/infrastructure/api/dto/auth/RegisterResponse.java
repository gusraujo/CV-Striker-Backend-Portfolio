package com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth;

public record RegisterResponse(
        String email,
        String message,
        boolean confirmationRequired
) {}
