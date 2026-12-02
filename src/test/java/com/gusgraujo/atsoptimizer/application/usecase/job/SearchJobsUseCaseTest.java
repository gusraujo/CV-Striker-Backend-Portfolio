package com.gusgraujo.atsoptimizer.application.usecase.job;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.JobHunterSearchPort;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchRequest;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SearchJobsUseCaseTest {

    private final JobHunterSearchPort port = mock(JobHunterSearchPort.class);
    private final SearchJobsUseCase useCase = new SearchJobsUseCase(port, new ObjectMapper());

    @Test
    void shouldGenerateStableHashAndDefaultLimit() {
        JobSearchProfile profile = new JobSearchProfile(
                "Backend Developer",
                "Senior",
                List.of("Spring Boot", "Java"),
                List.of("Sao Paulo"),
                null,
                List.of("pt", "en")
        );
        when(port.search(org.mockito.ArgumentMatchers.any())).thenReturn(new JobSearchResponse(List.of(), 0, List.of(), List.of(), false));

        useCase.execute("user-123", profile, null);

        ArgumentCaptor<JobSearchRequest> captor = ArgumentCaptor.forClass(JobSearchRequest.class);
        verify(port).search(captor.capture());
        JobSearchRequest request = captor.getValue();
        assertThat(request.userId()).isEqualTo("user-123");
        assertThat(request.limit()).isEqualTo(10);
        assertThat(request.profileHash()).hasSize(64);
        assertThat(request.profile().remotePreference()).isEqualTo("any");
    }

    @Test
    void shouldRejectInvalidLimit() {
        JobSearchProfile profile = new JobSearchProfile("Backend", null, List.of("Java"), List.of(), "any", List.of());

        assertThatThrownBy(() -> useCase.execute("user-123", profile, 51))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("limit");
    }

    @Test
    void shouldRejectInvalidRemotePreference() {
        JobSearchProfile profile = new JobSearchProfile("Backend", null, List.of("Java"), List.of(), "beach", List.of());

        assertThatThrownBy(() -> useCase.execute("user-123", profile, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("remotePreference");
    }
}
