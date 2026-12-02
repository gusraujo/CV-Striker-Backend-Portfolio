package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiImproveResumeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiResumeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiWorkExperienceRequest;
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
class AiServiceResumeImprovementAdapterTest {

    @Mock private AiServiceClient aiServiceClient;

    private AiServiceResumeImprovementAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AiServiceResumeImprovementAdapter(aiServiceClient, new ResumeVariantMapper());
    }

    @Test
    void improve_shouldUpdateSummaryFromAiServiceResponse() {
        ResumeVariantData original = sampleVariant("Original summary");
        MatchRecord matchRecord = sampleMatchRecord();

        when(aiServiceClient.post(eq(AiServiceResumeImprovementAdapter.IMPROVE_PATH),
                any(), eq(AiImproveResumeResponse.class)))
                .thenReturn(improveResponse("Improved summary from AI", List.of()));

        ResumeVariantData result = adapter.improve(original, matchRecord);

        assertThat(result.summary()).isEqualTo("Improved summary from AI");
    }

    @Test
    void improve_shouldKeepOriginalSummaryWhenResponseSummaryIsBlank() {
        ResumeVariantData original = sampleVariant("Keep this");
        MatchRecord matchRecord = sampleMatchRecord();

        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(improveResponse("", List.of()));

        ResumeVariantData result = adapter.improve(original, matchRecord);

        assertThat(result.summary()).isEqualTo("Keep this");
    }

    @Test
    void improve_shouldUpdateExperienceBulletsFromAiResponse() {
        Experience exp = new Experience("Acme Corp", "Engineer", "01", "2022", null, null,
                List.of("Old bullet"), List.of("Java"));
        ResumeVariantData original = new ResumeVariantData(
                "Summary", new Skills(List.of("Java"), List.of()),
                List.of(exp), List.of(), List.of(), List.of(), List.of(), List.of());

        AiWorkExperienceRequest aiExp = new AiWorkExperienceRequest(
                "Acme Corp", "Engineer", "2022-01", null,
                List.of("New bullet 1", "New bullet 2"), List.of("Java"));

        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(improveResponse("Summary", List.of(aiExp)));

        ResumeVariantData result = adapter.improve(original, sampleMatchRecord());

        assertThat(result.experiences()).hasSize(1);
        assertThat(result.experiences().get(0).description())
                .containsExactly("New bullet 1", "New bullet 2");
    }

    @Test
    void improve_shouldPreserveEducationAndProjectsUnchanged() {
        ResumeVariantData original = sampleVariant("Summary");

        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(improveResponse("New summary", List.of()));

        ResumeVariantData result = adapter.improve(original, sampleMatchRecord());

        assertThat(result.education()).isEqualTo(original.education());
        assertThat(result.projects()).isEqualTo(original.projects());
        assertThat(result.certifications()).isEqualTo(original.certifications());
    }

    @Test
    void improve_shouldThrowAiResponseParsingExceptionWhenResponseIsNull() {
        when(aiServiceClient.post(any(), any(), any())).thenReturn(null);

        assertThatThrownBy(() -> adapter.improve(sampleVariant("x"), sampleMatchRecord()))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void improve_shouldPropagateAiServiceExceptionFromClient() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenThrow(new AiServiceException("ai-service", "/ai/resume/improve",
                        503, "Service Unavailable", null));

        assertThatThrownBy(() -> adapter.improve(sampleVariant("x"), sampleMatchRecord()))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(503));
    }

    // ── helpers ─────────────────────────────────────────────────────────────────

    private ResumeVariantData sampleVariant(String summary) {
        return new ResumeVariantData(
                summary,
                new Skills(List.of("Java"), List.of("Communication")),
                List.of(),
                List.of(),
                List.of("AWS Certified"),
                List.of(),
                List.of(),
                List.of()
        );
    }

    private MatchRecord sampleMatchRecord() {
        return new MatchRecord("match-1", "user-1", "resume-1", null,
                "Job description text", "hash123",
                "Software Engineer", "Acme Corp",
                null, null, false, null, null, "v1");
    }

    private AiImproveResumeResponse improveResponse(String summary,
                                                     List<AiWorkExperienceRequest> experiences) {
        return new AiImproveResumeResponse(
                "req-1",
                new AiResumeRequest(
                        "variant", "user-1", "",
                        summary,
                        experiences,
                        List.of(),
                        List.of("Java"),
                        List.of("AWS Certified"),
                        List.of()
                )
        );
    }
}
