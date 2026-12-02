package com.gusgraujo.atsoptimizer.support;

import com.gusgraujo.atsoptimizer.domain.match.*;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.*;

import java.time.Instant;
import java.util.List;

public final class MatchTestData {

    private MatchTestData() {}

    public static final CategoryScore SKILLS_SCORE = new CategoryScore(
            85,
            List.of("Java", "Spring Boot"),
            List.of("Kubernetes")
    );

    public static final CategoryScore EXPERIENCE_SCORE = new CategoryScore(
            75,
            List.of("Backend Developer 2+ years"),
            List.of("Tech Lead experience")
    );

    public static final CategoryScore EDUCATION_SCORE = new CategoryScore(
            100,
            List.of("Bachelor in Computer Science"),
            List.of()
    );

    public static final CategoryScore LANGUAGES_SCORE = new CategoryScore(
            90,
            List.of("English"),
            List.of()
    );

    public static final CategoryScore MUST_HAVE_SCORE = new CategoryScore(
            80,
            List.of("Java", "REST APIs"),
            List.of("Microservices")
    );

    public static final ContentQualityScore SAMPLE_CONTENT_QUALITY = new ContentQualityScore(
            75, true, true, List.of("Add more quantified achievements")
    );

    public static final SeniorityMatchScore SAMPLE_SENIORITY_MATCH = new SeniorityMatchScore(
            80, 3, 4, "Mid-Senior"
    );

    public static final MatchResult SAMPLE_MATCH_RESULT = new MatchResult(
            82,
            78,
            SKILLS_SCORE,
            EXPERIENCE_SCORE,
            EDUCATION_SCORE,
            LANGUAGES_SCORE,
            MUST_HAVE_SCORE,
            List.<String>of(),
            List.of("Add Kubernetes to skills section", "Quantify REST API achievements"),
            "GOOD_FIT",
            List.of("Kubernetes"),
            85,
            80,
            SAMPLE_CONTENT_QUALITY,
            SAMPLE_SENIORITY_MATCH,
            null,
            null,
            List.of(),
            List.of(),
            82,
            List.of(),
            "",
            "",
            ""
    );

    public static final MatchResponse SAMPLE_MATCH_RESPONSE = new MatchResponse(
            82,
            78,
            new CategoryScoreResponse(85, List.of("Java", "Spring Boot"), List.of("Kubernetes")),
            new CategoryScoreResponse(75, List.of("Backend Developer 2+ years"), List.of("Tech Lead experience")),
            new CategoryScoreResponse(100, List.of("Bachelor in Computer Science"), List.of()),
            new CategoryScoreResponse(90, List.of("English"), List.of()),
            new CategoryScoreResponse(80, List.of("Java", "REST APIs"), List.of("Microservices")),
            List.of(),
            List.of("Add Kubernetes to skills section", "Quantify REST API achievements"),
            "GOOD_FIT",
            List.of("Kubernetes"),
            85,
            80,
            new ContentQualityResponse(75, true, true, List.of("Add more quantified achievements")),
            new SeniorityMatchResponse(80, 3, 4, "Mid-Senior"),
            null,
            null,
            List.of(),
            List.of(),
            82,
            List.of(),
            "",
            "",
            ""
    );

    public static final Instant SAMPLE_TIMESTAMP = Instant.parse("2024-01-01T00:00:00Z");

    public static final MatchRecord SAMPLE_MATCH_RECORD = new MatchRecord(
            "match-uuid-123",
            SecurityTestHelper.TEST_CANDIDATE_ID,
            null,
            null,
            "Java Backend Developer role...",
            null,
            "Senior Java Developer",
            "Acme Corp",
            SAMPLE_MATCH_RESULT,
            MatchStatus.CURRENT,
            false,
            SAMPLE_TIMESTAMP,
            SAMPLE_TIMESTAMP,
            "test-v1"
    );

    public static final MatchRecordResponse SAMPLE_MATCH_RECORD_RESPONSE = new MatchRecordResponse(
            "match-uuid-123",
            SecurityTestHelper.TEST_CANDIDATE_ID,
            null,
            null,
            "Senior Java Developer",
            "Acme Corp",
            MatchStatus.CURRENT,
            SAMPLE_TIMESTAMP,
            SAMPLE_TIMESTAMP,
            SAMPLE_MATCH_RESPONSE,
            false,
            null,
            false
    );
}
