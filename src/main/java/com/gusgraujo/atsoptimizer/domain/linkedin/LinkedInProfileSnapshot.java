package com.gusgraujo.atsoptimizer.domain.linkedin;

import java.time.Instant;

public record LinkedInProfileSnapshot(
        String id,
        String userId,
        String profileUrl,
        String rawText,
        SnapshotSource source,
        Instant createdAt,
        Instant updatedAt
) {
    public enum SnapshotSource { SCRAPING, EXPORT, MANUAL, RESUME }
}
