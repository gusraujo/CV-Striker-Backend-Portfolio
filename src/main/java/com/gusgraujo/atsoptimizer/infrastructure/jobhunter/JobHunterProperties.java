package com.gusgraujo.atsoptimizer.infrastructure.jobhunter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "job-hunter")
public record JobHunterProperties(
        String url,
        String serviceKey,
        Duration timeout
) {
    public JobHunterProperties {
        url = normalize(url, "http://localhost:8081");
        serviceKey = normalize(serviceKey, "");
        timeout = timeout == null ? Duration.ofSeconds(20) : timeout;
    }

    private static String normalize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
