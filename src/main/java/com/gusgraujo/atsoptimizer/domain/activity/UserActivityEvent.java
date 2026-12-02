package com.gusgraujo.atsoptimizer.domain.activity;

import java.time.Instant;

public record UserActivityEvent(
        String id,
        String userId,
        String eventName,
        String category,
        Instant occurredAt,
        String requestId,
        String sessionId,
        String source,
        String entityType,
        String entityId,
        String step,
        String outcome,
        Long durationMs,
        String metadataJson,
        String ipHash,
        String userAgentHash,
        Instant createdAt
) {
}
