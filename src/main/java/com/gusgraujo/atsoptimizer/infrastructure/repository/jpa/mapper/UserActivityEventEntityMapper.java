package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.activity.UserActivityEvent;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserActivityEventEntity;
import org.springframework.stereotype.Component;

@Component
public class UserActivityEventEntityMapper {

    public UserActivityEvent toDomain(UserActivityEventEntity entity) {
        return new UserActivityEvent(
                entity.getId() != null ? entity.getId().toString() : null,
                entity.getUserId(),
                entity.getEventName(),
                entity.getCategory(),
                entity.getOccurredAt(),
                entity.getRequestId(),
                entity.getSessionId(),
                entity.getSource(),
                entity.getEntityType(),
                entity.getEntityId(),
                entity.getStep(),
                entity.getOutcome(),
                entity.getDurationMs(),
                entity.getMetadataJson(),
                entity.getIpHash(),
                entity.getUserAgentHash(),
                entity.getCreatedAt()
        );
    }

    public UserActivityEventEntity toEntity(UserActivityEvent event) {
        UserActivityEventEntity entity = new UserActivityEventEntity();
        entity.setUserId(event.userId());
        entity.setEventName(event.eventName());
        entity.setCategory(event.category());
        entity.setOccurredAt(event.occurredAt());
        entity.setRequestId(event.requestId());
        entity.setSessionId(event.sessionId());
        entity.setSource(event.source());
        entity.setEntityType(event.entityType());
        entity.setEntityId(event.entityId());
        entity.setStep(event.step());
        entity.setOutcome(event.outcome());
        entity.setDurationMs(event.durationMs());
        entity.setMetadataJson(event.metadataJson());
        entity.setIpHash(event.ipHash());
        entity.setUserAgentHash(event.userAgentHash());
        return entity;
    }
}
