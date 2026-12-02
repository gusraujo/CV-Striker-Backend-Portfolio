package com.gusgraujo.atsoptimizer.infrastructure.aiservice;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "ai-service")
public record AiServiceProperties(
        String url,
        String serviceKey,
        Duration timeout,
        boolean enabled,
        boolean fallbackEnabled
) {
    public AiServiceProperties {
        url = normalize(url, "http://localhost:8000");
        serviceKey = normalize(serviceKey, "");
        timeout = timeout == null || timeout.isNegative() || timeout.isZero() ? Duration.ofSeconds(60) : timeout;
    }

    public long timeoutSeconds() {
        return timeout.toSeconds();
    }

    private static String normalize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
