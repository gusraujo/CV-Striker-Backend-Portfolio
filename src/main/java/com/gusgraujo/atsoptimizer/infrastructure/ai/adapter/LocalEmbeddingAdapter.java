package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.gusgraujo.atsoptimizer.application.port.EmbeddingPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Offline embedding via character trigram hashing.
 * No external API needed — works well for skill-name similarity.
 * Replace with GeminiEmbeddingAdapter if a native Google API key is available.
 */
@Component
@ConditionalOnProperty(name = "ats.embeddings.provider", havingValue = "local", matchIfMissing = true)
public class LocalEmbeddingAdapter implements EmbeddingPort {

    private static final int DIMENSIONS = 512;
    private static final String MODEL_ID = "local:trigram-hash-512:v1";

    @Override
    public String modelId() {
        return MODEL_ID;
    }

    @Override
    public List<Double> embed(String text) {
        String normalized = text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim();
        String[] tokens = normalized.split("\\s+");

        double[] vector = new double[DIMENSIONS];

        for (String token : tokens) {
            if (token.isEmpty()) continue;
            String padded = " " + token + " ";
            for (int i = 0; i <= padded.length() - 3; i++) {
                String trigram = padded.substring(i, i + 3);
                int hash = Math.abs(trigram.hashCode()) % DIMENSIONS;
                vector[hash] += 1.0;
            }
        }

        // L2 normalize
        double norm = 0;
        for (double v : vector) norm += v * v;
        norm = Math.sqrt(norm);

        List<Double> result = new ArrayList<>(DIMENSIONS);
        for (double v : vector) {
            result.add(norm > 0 ? v / norm : 0.0);
        }
        return result;
    }
}
