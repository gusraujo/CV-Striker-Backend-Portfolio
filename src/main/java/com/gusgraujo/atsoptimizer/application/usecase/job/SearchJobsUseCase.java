package com.gusgraujo.atsoptimizer.application.usecase.job;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.JobHunterSearchPort;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchRequest;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SearchJobsUseCase {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;
    private static final List<String> ALLOWED_REMOTE_PREFERENCES = List.of("remote", "hybrid", "onsite", "any");

    private final JobHunterSearchPort jobHunterSearchPort;
    private final ObjectMapper objectMapper;

    public JobSearchResponse execute(String userId, JobSearchProfile profile, Integer requestedLimit) {
        validate(userId, profile);
        int limit = normalizeLimit(requestedLimit);
        String profileHash = hashProfile(profile);
        return jobHunterSearchPort.search(new JobSearchRequest(userId, profileHash, profile, limit));
    }

    private void validate(String userId, JobSearchProfile profile) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Authenticated user is required.");
        }
        if (profile == null) {
            throw new IllegalArgumentException("Job search profile is required.");
        }
        if (profile.skills().size() > 80) {
            throw new IllegalArgumentException("Profile skills cannot exceed 80 items.");
        }
        if (!ALLOWED_REMOTE_PREFERENCES.contains(profile.remotePreference())) {
            throw new IllegalArgumentException("remotePreference must be one of: remote, hybrid, onsite, any.");
        }
    }

    private int normalizeLimit(Integer requestedLimit) {
        if (requestedLimit == null) {
            return DEFAULT_LIMIT;
        }
        if (requestedLimit < 1 || requestedLimit > MAX_LIMIT) {
            throw new IllegalArgumentException("limit must be between 1 and 50.");
        }
        return requestedLimit;
    }

    private String hashProfile(JobSearchProfile profile) {
        try {
            Map<String, Object> canonical = Map.of(
                    "targetTitle", normalize(profile.targetTitle()),
                    "seniority", normalize(profile.seniority()),
                    "skills", normalizedSorted(profile.skills()),
                    "preferredLocations", normalizedSorted(profile.preferredLocations()),
                    "remotePreference", normalize(profile.remotePreference()),
                    "languages", normalizedSorted(profile.languages())
            );
            byte[] payload = objectMapper.writeValueAsBytes(canonical);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(payload);
            return toHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate job search profile hash.", e);
        }
    }

    private List<String> normalizedSorted(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .map(this::normalize)
                .filter(value -> value != null && !value.isBlank())
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }
}
