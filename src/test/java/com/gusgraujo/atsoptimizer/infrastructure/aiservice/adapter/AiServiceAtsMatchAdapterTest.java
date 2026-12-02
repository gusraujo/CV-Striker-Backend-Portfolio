package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.job.Company;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.job.Requirements;
import com.gusgraujo.atsoptimizer.domain.job.Role;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiMatchAnalyzeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiMatchAnalyzeResponse.AiMatchScore;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceAtsMatchAdapterTest {

    @Mock private AiServiceClient aiServiceClient;

    private AiServiceAtsMatchAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AiServiceAtsMatchAdapter(aiServiceClient, new ResumeVariantMapper());
    }

    @Test
    void matchResume_shouldMapScoreAndVerdict() {
        when(aiServiceClient.post(eq(AiServiceAtsMatchAdapter.MATCH_PATH), any(), eq(AiMatchAnalyzeResponse.class)))
                .thenReturn(response(78, "GOOD_MATCH", List.of("Java", "Spring"), List.of("Kubernetes"), List.of("K8s"), List.of("Learn K8s")));

        MatchResult result = adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null);

        assertThat(result.overallScore()).isEqualTo(78);
        assertThat(result.atsScore()).isEqualTo(78);
        assertThat(result.verdict()).isEqualTo("GOOD_MATCH");
    }

    @Test
    void matchResume_shouldMapKeywordGapsAndSuggestions() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(response(60, "PARTIAL_MATCH", List.of(), List.of(), List.of("Docker", "Kafka"), List.of("Add Docker exp")));

        MatchResult result = adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null);

        assertThat(result.keywordGaps()).containsExactly("Docker", "Kafka");
        assertThat(result.suggestions()).containsExactly("Add Docker exp");
    }

    @Test
    void matchResume_shouldMapStrengthsAndGapsInSkillsCategoryScore() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(response(80, "STRONG_MATCH", List.of("Java", "REST"), List.of("GraphQL"), List.of(), List.of()));

        MatchResult result = adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null);

        assertThat(result.skills().matched()).containsExactly("Java", "REST");
        assertThat(result.skills().missing()).containsExactly("GraphQL");
        assertThat(result.skills().score()).isEqualTo(80);
    }

    @Test
    void match_shouldDelegateToAiServiceWithCandidateData() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(response(55, "WEAK_MATCH", List.of(), List.of(), List.of(), List.of()));

        MatchResult result = adapter.match(sampleCandidate(), sampleJob());

        assertThat(result.overallScore()).isEqualTo(55);
    }

    @Test
    void matchResume_shouldMapExecutiveDiagnosis() {
        AiMatchAnalyzeResponse resp = new AiMatchAnalyzeResponse(
                "req-1",
                new AiMatchScore(0.75, 75, "GOOD_MATCH"),
                List.of(), List.of(), List.of(), List.of(),
                "Candidato com boa aderência técnica, mas sem experiência em Kubernetes.",
                null,
                null, null,
                null
        );
        when(aiServiceClient.post(any(), any(), any())).thenReturn(resp);

        MatchResult result = adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null);

        assertThat(result.executiveDiagnosis()).isEqualTo("Candidato com boa aderência técnica, mas sem experiência em Kubernetes.");
    }

    @Test
    void matchResume_shouldMapRagMetadataWhenAiServiceReturnsIt() {
        var resp = new AiMatchAnalyzeResponse(
                "req-1",
                new AiMatchScore(0.82, 82, "GOOD_MATCH"),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null,
                null,
                null,
                true,
                List.of("skill_taxonomy", "recruiter_rubrics"),
                List.of("rubric:backend-senior"),
                List.of(),
                3,
                42L,
                "text-embedding-004"
        );
        when(aiServiceClient.post(any(), any(), any())).thenReturn(resp);

        MatchResult result = adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null);

        assertThat(result.ragMetadata().used()).isTrue();
        assertThat(result.ragMetadata().collections()).containsExactly("skill_taxonomy", "recruiter_rubrics");
        assertThat(result.ragMetadata().sources()).containsExactly("rubric:backend-senior");
        assertThat(result.ragMetadata().retrievedChunks()).isEqualTo(3);
        assertThat(result.ragMetadata().retrievalLatencyMs()).isEqualTo(42L);
        assertThat(result.ragMetadata().embeddingModel()).isEqualTo("text-embedding-004");
    }

    @Test
    void matchResume_shouldThrowAiResponseParsingExceptionWhenResponseIsNull() {
        when(aiServiceClient.post(any(), any(), any())).thenReturn(null);

        assertThatThrownBy(() -> adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void matchResume_shouldThrowAiResponseParsingExceptionWhenMatchScoreIsNull() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(new AiMatchAnalyzeResponse("req", null, List.of(), List.of(), List.of(), List.of(), null, null, null, null, null));

        assertThatThrownBy(() -> adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void matchResume_shouldPropagateAiServiceException() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenThrow(new AiServiceException("ai-service", MATCH_PATH, 503, "Unavailable", null));

        assertThatThrownBy(() -> adapter.matchResume(sampleResume(), samplePersonalInfo(), sampleJob(), null))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(503));
    }

    // ── helpers ─────────────────────────────────────────────────────────────────

    private static final String MATCH_PATH = AiServiceAtsMatchAdapter.MATCH_PATH;

    private AiMatchAnalyzeResponse response(int percentage, String label,
                                             List<String> strengths, List<String> gaps,
                                             List<String> missingKeywords, List<String> recommendations) {
        var skillsCat = new AiMatchAnalyzeResponse.AiCategoryScore(percentage, strengths, gaps);
        var emptyCat  = new AiMatchAnalyzeResponse.AiCategoryScore(0, List.of(), List.of());
        var catScores = new AiMatchAnalyzeResponse.AiCategoryScores(
                skillsCat, emptyCat, emptyCat, emptyCat, emptyCat
        );
        return new AiMatchAnalyzeResponse(
                "req-1",
                new AiMatchScore(percentage / 100.0, percentage, label),
                strengths,
                gaps,
                missingKeywords,
                recommendations,
                null,
                null,
                null, null,
                catScores
        );
    }

    private Resume sampleResume() {
        return new Resume("res-1", "user-1", "My Resume", null,
                "Java developer with 5 years experience",
                new Skills(List.of("Java", "Spring"), List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(),
                null, null, null);
    }

    private PersonalInfo samplePersonalInfo() {
        return new PersonalInfo("John Doe", "john@example.com", null, null, null, null);
    }

    private Candidate sampleCandidate() {
        return new Candidate("cand-1", samplePersonalInfo(), "Senior Java developer",
                new Skills(List.of("Java"), List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                "user-1", null, null, null, null);
    }

    private Job sampleJob() {
        return new Job(
                new Company("Acme Corp", null, null, null, List.of(), List.of(), List.of(), null),
                new Role("Backend Engineer", null, null, null, null, null, null),
                new Requirements(List.of("Build APIs"), List.of("Java", "Spring"), List.of("Kotlin"),
                        List.of(), List.of(), List.of(), List.of()),
                null
        );
    }
}
