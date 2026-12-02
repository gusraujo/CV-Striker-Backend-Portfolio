package com.gusgraujo.atsoptimizer.domain.userprofile;

import java.time.Instant;

public record UserProfile(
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
