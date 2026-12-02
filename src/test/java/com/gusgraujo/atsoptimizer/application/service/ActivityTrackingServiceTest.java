package com.gusgraujo.atsoptimizer.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.UserActivityEventRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.activity.UserActivityEvent;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityRequestContext;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityRequestContextResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityTrackingServiceTest {

    @Mock
    private UserActivityEventRepositoryPort repository;

    @Mock
    private ActivityRequestContextResolver requestContextResolver;

    @InjectMocks
    private ActivityTrackingService activityTrackingService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void track_shouldPersistEventWithResolvedRequestContextAndSerializedMetadata() {
        activityTrackingService = new ActivityTrackingService(repository, requestContextResolver, objectMapper);
        when(requestContextResolver.resolve()).thenReturn(new ActivityRequestContext(
                "req-123",
                "session-abc",
                "POST /api/match",
                "ip-hash",
                "ua-hash"
        ));

        activityTrackingService.track(
                "user-1",
                "match_completed",
                "match",
                "SUCCESS",
                "match",
                "match-1",
                "match",
                154L,
                Map.of("overallScore", 87)
        );

        ArgumentCaptor<UserActivityEvent> captor = ArgumentCaptor.forClass(UserActivityEvent.class);
        verify(repository).save(captor.capture());

        UserActivityEvent saved = captor.getValue();
        assertThat(saved.userId()).isEqualTo("user-1");
        assertThat(saved.eventName()).isEqualTo("match_completed");
        assertThat(saved.requestId()).isEqualTo("req-123");
        assertThat(saved.sessionId()).isEqualTo("session-abc");
        assertThat(saved.source()).isEqualTo("POST /api/match");
        assertThat(saved.ipHash()).isEqualTo("ip-hash");
        assertThat(saved.userAgentHash()).isEqualTo("ua-hash");
        assertThat(saved.metadataJson()).contains("\"overallScore\":87");
    }
}
