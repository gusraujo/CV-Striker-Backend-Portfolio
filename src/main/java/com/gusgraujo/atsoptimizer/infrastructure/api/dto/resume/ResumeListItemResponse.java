package com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume;

import java.time.Instant;

public record ResumeListItemResponse(
        String id,
        String name,
        String templateId,
        Instant createdAt,
        Instant updatedAt
) {}
