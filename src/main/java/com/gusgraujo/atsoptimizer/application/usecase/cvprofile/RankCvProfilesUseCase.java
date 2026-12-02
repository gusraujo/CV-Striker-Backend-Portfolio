package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileKeywordRanker;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileFreshnessService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankCvProfilesUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileKeywordRanker ranker;
    private final CvProfileFreshnessService freshnessService;
    private final CvProfileRankCache cache;

    public Result execute(String userId, String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            throw new IllegalArgumentException("jobDescription is required");
        }

        String cacheKey = userId + ":" + sha256(jobDescription.strip());
        return cache.get(cacheKey)
            .map(results -> new Result(results, true))
            .orElseGet(() -> {
                List<CvProfile> profiles = repository.findTop10ActiveByUserId(userId);
                List<CvProfileRankResult> results = rank(profiles, jobDescription);
                cache.put(cacheKey, results);
                return new Result(results, false);
            });
    }

    private List<CvProfileRankResult> rank(List<CvProfile> profiles, String jobDescription) {
        if (profiles.isEmpty()) {
            return List.of();
        }
        CvProfile base = profiles.stream().filter(CvProfile::base).findFirst().orElse(null);
        return profiles.stream()
            .map(profile -> ranker.rank(profile, jobDescription, freshnessService.isOutdated(profile, base)))
            .sorted(Comparator.comparingInt(CvProfileRankResult::score).reversed())
            .toList();
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to hash job description", ex);
        }
    }

    public record Result(List<CvProfileRankResult> results, boolean cached) {}
}
