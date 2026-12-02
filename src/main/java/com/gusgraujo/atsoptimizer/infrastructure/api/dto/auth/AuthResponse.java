package com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth;

import com.gusgraujo.atsoptimizer.domain.user.UserRole;

public record AuthResponse(
        String token,
        UserRole role
) {}
