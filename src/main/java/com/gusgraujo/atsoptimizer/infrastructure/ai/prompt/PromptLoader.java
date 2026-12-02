package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PromptLoader {

    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    /**
     * Loads a prompt file from resources/prompts/{key}.txt.
     * Results are cached in memory — restart the application to pick up changes.
     *
     * @param key relative path without extension, e.g. "ats-match-system" or "skills/tech-synonyms"
     */
    public String load(String key) {
        return cache.computeIfAbsent(key, this::readFromClasspath);
    }

    private String readFromClasspath(String key) {
        String path = "prompts/" + key + ".txt";
        try {
            ClassPathResource resource = new ClassPathResource(path);
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Prompt file not found: " + path, e);
        }
    }
}
