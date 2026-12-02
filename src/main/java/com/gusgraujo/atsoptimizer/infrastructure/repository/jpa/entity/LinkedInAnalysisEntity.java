package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.LinkedInAnalysisResultConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(
    name = "linkedin_analyses",
    indexes = {
        @Index(name = "idx_linkedin_analyses_user",     columnList = "userId, createdAt DESC"),
        @Index(name = "idx_linkedin_analyses_snapshot", columnList = "snapshotId, createdAt DESC")
    }
)
public class LinkedInAnalysisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String snapshotId;

    private String parentAnalysisId;

    @Convert(converter = LinkedInAnalysisResultConverter.class)
    @Column(columnDefinition = "text", nullable = false)
    private LinkedInAnalysisResult result;

    private String creditTransactionId;

    @CreationTimestamp
    private Instant createdAt;

    public LinkedInAnalysisEntity() {}
}
