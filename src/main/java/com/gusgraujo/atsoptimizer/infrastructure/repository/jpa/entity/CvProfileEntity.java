package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileDerivationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "cv_profiles")
public class CvProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CvProfileType profileType;

    private String baseProfileId;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CvProfileStatus status;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CvProfileDerivationType derivationType = CvProfileDerivationType.MANUAL;

    private String sourceResumeId;

    @Column(nullable = false)
    private int baseVersion = 1;

    @Column(nullable = false)
    private int syncedBaseVersion = 1;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(length = 120)
    private String targetRole;

    @Column(nullable = false, length = 50)
    private String area;

    @Column(nullable = false, length = 30)
    private String seniority;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private List<String> priorityKeywords = new ArrayList<>();

    @Column(name = "is_primary", nullable = false)
    private boolean primaryProfile;

    @Column(length = 50)
    private String templateId;

    @Column(length = 50)
    private String colorId;

    @Column(nullable = false, length = 10)
    private String lang;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ResumeVariantData resumeData;

    private Instant lastUsedAt;

    private Instant archivedAt;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
