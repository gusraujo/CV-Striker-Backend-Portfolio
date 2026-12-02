package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractCandidateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractCandidateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceCandidateExtractionAdapterTest {

    @Mock private AiServiceClient aiServiceClient;

    private AiServiceCandidateExtractionAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AiServiceCandidateExtractionAdapter(aiServiceClient);
    }

    @Test
    void extractFromText_shouldReturnCandidateFromAiService() {
        Candidate candidate = sampleCandidate();
        when(aiServiceClient.post(eq(AiServiceCandidateExtractionAdapter.EXTRACT_PATH), any(), eq(AiExtractCandidateResponse.class)))
                .thenReturn(new AiExtractCandidateResponse("req-1", candidate, false));

        Candidate result = adapter.extractFromText("Raw CV text here");

        assertThat(result.personalInfo().name()).isEqualTo("Jane Doe");
        assertThat(result.skills().technical()).containsExactly("Java", "Spring");

        ArgumentCaptor<AiExtractCandidateRequest> requestCaptor =
                ArgumentCaptor.forClass(AiExtractCandidateRequest.class);
        verify(aiServiceClient).post(eq(AiServiceCandidateExtractionAdapter.EXTRACT_PATH),
                requestCaptor.capture(), eq(AiExtractCandidateResponse.class));
        assertThat(requestCaptor.getValue().rawCvText()).isEqualTo("Raw CV text here");
        assertThat(requestCaptor.getValue().userId()).isEqualTo("unknown");
    }

    @Test
    void extractFromText_shouldThrowAiResponseParsingExceptionWhenResponseIsNull() {
        when(aiServiceClient.post(any(), any(), any())).thenReturn(null);

        assertThatThrownBy(() -> adapter.extractFromText("raw text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void extractFromText_shouldThrowAiResponseParsingExceptionWhenCandidateIsNull() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(new AiExtractCandidateResponse("req-1", null, false));

        assertThatThrownBy(() -> adapter.extractFromText("raw text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void extractFromText_shouldPropagateAiServiceException() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenThrow(new AiServiceException("ai-service", AiServiceCandidateExtractionAdapter.EXTRACT_PATH,
                        503, "Service Unavailable", null));

        assertThatThrownBy(() -> adapter.extractFromText("raw text"))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(503));
    }

    private Candidate sampleCandidate() {
        return new Candidate(
                null,
                new PersonalInfo("Jane Doe", "jane@example.com", null, null, null, null),
                "Experienced Java developer",
                new Skills(List.of("Java", "Spring"), List.of("Communication")),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                "user-1", null, null, null, null
        );
    }
}
