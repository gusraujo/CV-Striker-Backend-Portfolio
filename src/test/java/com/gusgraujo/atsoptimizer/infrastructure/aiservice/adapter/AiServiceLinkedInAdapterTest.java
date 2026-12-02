package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiLinkedInAnalyzeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiLinkedInAnalyzeResponse;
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
class AiServiceLinkedInAdapterTest {

    @Mock private AiServiceClient aiServiceClient;

    private AiServiceLinkedInAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AiServiceLinkedInAdapter(aiServiceClient);
    }

    @Test
    void analyze_shouldReturnAnalysisFromAiService() {
        LinkedInAnalysisResult analysis = sampleResult(85);
        when(aiServiceClient.post(eq(AiServiceLinkedInAdapter.ANALYZE_PATH), any(), eq(AiLinkedInAnalyzeResponse.class)))
                .thenReturn(new AiLinkedInAnalyzeResponse("req-1", analysis, false));

        LinkedInAnalysisResult result = adapter.analyze("My LinkedIn profile text");

        assertThat(result.overallScore()).isEqualTo(85);
        assertThat(result.recruiterSummary()).isEqualTo("Strong senior profile");

        ArgumentCaptor<AiLinkedInAnalyzeRequest> requestCaptor =
                ArgumentCaptor.forClass(AiLinkedInAnalyzeRequest.class);
        verify(aiServiceClient).post(eq(AiServiceLinkedInAdapter.ANALYZE_PATH),
                requestCaptor.capture(), eq(AiLinkedInAnalyzeResponse.class));
        assertThat(requestCaptor.getValue().profileText()).isEqualTo("My LinkedIn profile text");
        assertThat(requestCaptor.getValue().userId()).isEqualTo("unknown");
    }

    @Test
    void analyze_shouldThrowAiResponseParsingExceptionWhenResponseIsNull() {
        when(aiServiceClient.post(any(), any(), any())).thenReturn(null);

        assertThatThrownBy(() -> adapter.analyze("profile text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void analyze_shouldThrowAiResponseParsingExceptionWhenAnalysisIsNull() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(new AiLinkedInAnalyzeResponse("req-1", null, false));

        assertThatThrownBy(() -> adapter.analyze("profile text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void analyze_shouldPropagateAiServiceException() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenThrow(new AiServiceException("ai-service", AiServiceLinkedInAdapter.ANALYZE_PATH,
                        503, "Service Unavailable", null));

        assertThatThrownBy(() -> adapter.analyze("profile text"))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(503));
    }

    private LinkedInAnalysisResult sampleResult(int score) {
        return new LinkedInAnalysisResult(
                score, 80, 75, 90,
                "Good headline", "Strong about", "Solid experience", "Good skills",
                List.of("Java expertise"), List.of("Add metrics"), List.of("Update summary"), List.of("AWS"),
                "Senior Backend Engineer", "Experienced engineer",
                List.of("Built REST APIs"), List.of("Java", "Spring"),
                "Strong senior profile",
                "Strong progression", "Consistent narrative", "Backend focus",
                List.of("Leadership"), List.of("Open source"),
                List.of()
        );
    }
}
