package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.EmbeddingPort;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.EmbeddingCacheJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.EmbeddingCacheEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingCacheService {

    private final EmbeddingPort embeddingPort;
    private final EmbeddingCacheJpaRepository dbCache;
    private final ObjectMapper objectMapper;

    // L1: hot in-memory cache — survives only the current JVM lifetime
    private final ConcurrentHashMap<String, List<Double>> l1 = new ConcurrentHashMap<>();

    public List<Double> getOrCompute(String text) {
        String normalizedText = normalizeText(text);
        String key = sha256(modelId() + "|" + normalizedText);

        // L1 hit
        List<Double> cached = l1.get(key);
        if (cached != null) return cached;

        // L2 hit (DB)
        Optional<EmbeddingCacheEntity> dbEntry = dbCache.findById(key);
        if (dbEntry.isPresent()) {
            List<Double> vector = deserialize(dbEntry.get().getVector());
            l1.put(key, vector);
            return vector;
        }

        // Compute and persist
        List<Double> vector = embeddingPort.embed(normalizedText);
        l1.put(key, vector);
        persist(key, vector);
        return vector;
    }

    private void persist(String key, List<Double> vector) {
        try {
            EmbeddingCacheEntity entity = new EmbeddingCacheEntity();
            entity.setCacheKey(key);
            entity.setVector(objectMapper.writeValueAsString(vector));
            dbCache.save(entity);
        } catch (Exception e) {
            log.warn("Failed to persist embedding to DB cache: {}", e.getMessage());
        }
    }

    private List<Double> deserialize(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Failed to deserialize embedding from DB cache: {}", e.getMessage());
            return List.of();
        }
    }

    private String modelId() {
        String modelId = embeddingPort.modelId();
        return modelId == null || modelId.isBlank()
                ? embeddingPort.getClass().getName()
                : modelId.trim();
    }

    private String normalizeText(String text) {
        return text == null ? "" : text.trim();
    }

    private String sha256(String text) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
