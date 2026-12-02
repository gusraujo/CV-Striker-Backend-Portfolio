package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RagMetadata(
        boolean used,
        List<String> collections,
        List<String> sources,
        int retrievedChunks,
        long retrievalLatencyMs,
        String embeddingModel
) {
    public RagMetadata {
        collections = collections == null ? List.of() : List.copyOf(collections);
        sources = sources == null ? List.of() : List.copyOf(sources);
        embeddingModel = embeddingModel == null ? "" : embeddingModel;
    }

    public static RagMetadata empty() {
        return new RagMetadata(false, List.of(), List.of(), 0, 0, "");
    }
}
