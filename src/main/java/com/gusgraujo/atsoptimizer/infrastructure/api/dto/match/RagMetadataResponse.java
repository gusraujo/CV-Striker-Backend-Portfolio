package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record RagMetadataResponse(
        boolean used,
        List<String> collections,
        List<String> sources,
        int retrievedChunks,
        long retrievalLatencyMs,
        String embeddingModel
) {}
