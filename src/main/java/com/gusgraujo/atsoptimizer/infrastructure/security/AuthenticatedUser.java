package com.gusgraujo.atsoptimizer.infrastructure.security;

import com.gusgraujo.atsoptimizer.domain.user.UserRole;

public record AuthenticatedUser(
        String externalId,
        String email,
        UserRole role
) {}