package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.job.Company;
import com.gusgraujo.atsoptimizer.domain.job.EvaluationCriteria;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.job.Requirements;
import com.gusgraujo.atsoptimizer.domain.job.Role;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractJobRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractJobResponse;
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
class AiServiceJobExtractionAdapterTest {

    @Mock private AiServiceClient aiServiceClient;

    private AiServiceJobExtractionAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AiServiceJobExtractionAdapter(aiServiceClient);
    }

    @Test
    void extract_shouldReturnJobFromAiService() {
        Job job = sampleJob();
        when(aiServiceClient.post(eq(AiServiceJobExtractionAdapter.EXTRACT_PATH), any(), eq(AiExtractJobResponse.class)))
                .thenReturn(new AiExtractJobResponse("req-1", job, false));

        Job result = adapter.extract("Raw job posting text");

        assertThat(result.company().name()).isEqualTo("Acme Corp");
        assertThat(result.role().jobTitle()).isEqualTo("Backend Engineer");

        ArgumentCaptor<AiExtractJobRequest> requestCaptor = ArgumentCaptor.forClass(AiExtractJobRequest.class);
        verify(aiServiceClient).post(eq(AiServiceJobExtractionAdapter.EXTRACT_PATH),
                requestCaptor.capture(), eq(AiExtractJobResponse.class));
        assertThat(requestCaptor.getValue().rawJobText()).isEqualTo("Raw job posting text");
        assertThat(requestCaptor.getValue().userId()).isEqualTo("unknown");
    }

    @Test
    void extract_shouldThrowAiResponseParsingExceptionWhenResponseIsNull() {
        when(aiServiceClient.post(any(), any(), any())).thenReturn(null);

        assertThatThrownBy(() -> adapter.extract("raw text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void extract_shouldThrowAiResponseParsingExceptionWhenJobIsNull() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenReturn(new AiExtractJobResponse("req-1", null, false));

        assertThatThrownBy(() -> adapter.extract("raw text"))
                .isInstanceOf(AiResponseParsingException.class);
    }

    @Test
    void extract_shouldPropagateAiServiceException() {
        when(aiServiceClient.post(any(), any(), any()))
                .thenThrow(new AiServiceException("ai-service", AiServiceJobExtractionAdapter.EXTRACT_PATH,
                        422, "Unprocessable Entity", null));

        assertThatThrownBy(() -> adapter.extract("raw text"))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(422));
    }

    private Job sampleJob() {
        return new Job(
                new Company("Acme Corp", "Tech", "51-200", "Scale-up", List.of(), List.of(), List.of("Java"), null),
                new Role("Backend Engineer", "Engineering", "Senior", "5+", "Full-time", "Remote", "Remote"),
                new Requirements(List.of("Build APIs"), List.of("Java", "Spring"), List.of("Kotlin"),
                        List.of(), List.of(), List.of(), List.of()),
                new EvaluationCriteria(List.of("Java"), List.of("Kotlin"), List.of())
        );
    }
}
