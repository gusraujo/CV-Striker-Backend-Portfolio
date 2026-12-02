package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.MatchStatus;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.MatchResultConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "match_records")
public class MatchRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String candidateId;

    private String resumeId;

    private String cvProfileId;

    @Column(columnDefinition = "text", nullable = false)
    private String jobDescription;

    @Column(length = 64)
    private String jobDescriptionHash;

    private String jobTitle;

    private String companyName;

    @Convert(converter = MatchResultConverter.class)
    @Column(columnDefinition = "text", nullable = false)
    private MatchResult matchResult;

    private int overallScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status;

    @Column(nullable = false)
    private boolean keywordsAdded = false;

    @Column(length = 16)
    private String pipelineVersion;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public MatchRecordEntity() {
    }
}
