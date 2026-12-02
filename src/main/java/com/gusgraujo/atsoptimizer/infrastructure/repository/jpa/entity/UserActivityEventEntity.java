package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "user_activity_events",
        indexes = {
                @Index(name = "idx_user_activity_user_time", columnList = "userId,occurredAt"),
                @Index(name = "idx_user_activity_event_time", columnList = "eventName,occurredAt"),
                @Index(name = "idx_user_activity_category_time", columnList = "category,occurredAt"),
                @Index(name = "idx_user_activity_request", columnList = "requestId"),
                @Index(name = "idx_user_activity_entity", columnList = "entityType,entityId")
        }
)
public class UserActivityEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String userId;

    @Column(nullable = false, length = 120)
    private String eventName;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private Instant occurredAt;

    private String requestId;

    private String sessionId;

    private String source;

    private String entityType;

    private String entityId;

    private String step;

    @Column(nullable = false, length = 40)
    private String outcome;

    private Long durationMs;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String metadataJson;

    private String ipHash;

    private String userAgentHash;

    @CreationTimestamp
    private Instant createdAt;
}
