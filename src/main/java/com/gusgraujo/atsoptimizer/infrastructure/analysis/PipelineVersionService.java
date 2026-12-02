package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Computes a stable version string for the match scoring pipeline.
 * The version is derived from the system prompt content plus hardcoded
 * weight constants, ensuring cache invalidation whenever scoring logic changes.
 * Bump WEIGHTS_VERSION when composite weights or penalty factors are modified.
 */
@Component
@RequiredArgsConstructor
public class PipelineVersionService {

    private static final Logger log = LoggerFactory.getLogger(PipelineVersionService.class);

    private static final String WEIGHTS_VERSION = "w3";

    private final PromptLoader promptLoader;

    @Getter
    private String currentVersion;

    @PostConstruct
    void init() {
        try {
            String systemPrompt = promptLoader.load("ats-match-system");
            String combined = systemPrompt + "|" + WEIGHTS_VERSION;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(combined.getBytes(StandardCharsets.UTF_8));
            currentVersion = HexFormat.of().formatHex(bytes).substring(0, 8);
            log.info("Pipeline version: {}", currentVersion);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
