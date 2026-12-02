package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CvProfileRankResult;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CvProfileRankCache {

    private static final Duration TTL = Duration.ofMinutes(10);
    private final Cache<String, List<CvProfileRankResult>> cache = Caffeine.newBuilder()
        .expireAfterWrite(TTL)
        .maximumSize(10_000)
        .build();

    public Optional<List<CvProfileRankResult>> get(String key) {
        return Optional.ofNullable(cache.getIfPresent(key));
    }

    public void put(String key, List<CvProfileRankResult> results) {
        cache.put(key, results);
    }

    public void evictUser(String userId) {
        String prefix = userId + ":";
        cache.asMap().keySet().removeIf(key -> key.startsWith(prefix));
    }
}
