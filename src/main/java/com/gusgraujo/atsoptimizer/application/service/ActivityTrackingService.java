package com.gusgraujo.atsoptimizer.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.UserActivityEventRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.activity.UserActivityEvent;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityRequestContext;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityRequestContextResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

/**
 * Persiste eventos de produto no banco (user_activity_events).
 *
 * Responsabilidade: histórico durável, consultável via SQL/Grafana para
 * análises de funil, fricção e uso por feature.
 *
 * NÃO registra métricas Micrometer — isso é responsabilidade do MetricsService.
 * Banco = analytics histórico; Micrometer = alertas operacionais em tempo real.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityTrackingService {

    private final UserActivityEventRepositoryPort repository;
    private final ActivityRequestContextResolver requestContextResolver;
    private final ObjectMapper objectMapper;

    public void track(
            String userId,
            String eventName,
            String category,
            String outcome,
            String entityType,
            String entityId,
            String step,
            Long durationMs,
            Map<String, Object> metadata
    ) {
        ActivityRequestContext requestContext = requestContextResolver.resolve();
        UserActivityEvent event = new UserActivityEvent(
                null,
                userId,
                eventName,
                category,
                Instant.now(),
                requestContext.requestId(),
                requestContext.sessionId(),
                requestContext.source(),
                entityType,
                entityId,
                step,
                outcome,
                durationMs,
                serializeMetadata(metadata),
                requestContext.ipHash(),
                requestContext.userAgentHash(),
                null
        );
        repository.save(event);
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize activity metadata", e);
            return "{\"serializationError\":true}";
        }
    }
}
