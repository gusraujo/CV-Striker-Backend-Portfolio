package com.gusgraujo.atsoptimizer.infrastructure.activity;

public record ActivityRequestContext(
        String requestId,
        String sessionId,
        String source,
        String ipHash,
        String userAgentHash
) {
    public static ActivityRequestContext empty() {
        return new ActivityRequestContext(null, null, null, null, null);
    }
}
