package com.gusgraujo.atsoptimizer.infrastructure.api.dto.userprofile;

import java.time.Instant;

public record UserProfileResponse(
        String id,
        String userId,
        String name,
        String email,
        String phone,
        String city,
        String state,
        String linkedin,
        String github,
        String portfolio,
        Instant createdAt,
        Instant updatedAt
) {}
