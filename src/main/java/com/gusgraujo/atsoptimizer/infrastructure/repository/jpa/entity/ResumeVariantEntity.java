package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.ResumeVariantDataConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "resume_variants")
public class ResumeVariantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String matchId;

    private String candidateId;

    @Convert(converter = ResumeVariantDataConverter.class)
    @Column(columnDefinition = "TEXT", nullable = false)
    private ResumeVariantData data;

    @Convert(converter = ResumeVariantDataConverter.class)
    @Column(columnDefinition = "TEXT")
    private ResumeVariantData improvedData;

    private Instant improvedAt;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public ResumeVariantEntity() {}
}
