package com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin;

import java.time.Instant;

public record LinkedInSnapshotResponse(
        String id,
        String profileUrl,
        String source,
        int rawTextLength,
        String rawText,
        Instant createdAt,
        Instant updatedAt
) {}
