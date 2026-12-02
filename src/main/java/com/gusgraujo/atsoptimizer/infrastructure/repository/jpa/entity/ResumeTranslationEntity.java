package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.ResumeVariantDataConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(
        name = "resume_translations",
        uniqueConstraints = @UniqueConstraint(name = "uk_resume_translations_match_language", columnNames = {"match_id", "target_language"})
)
public class ResumeTranslationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "match_id", nullable = false)
    private String matchId;

    @Column(name = "target_language", nullable = false, length = 8)
    private String targetLanguage;

    @Convert(converter = ResumeVariantDataConverter.class)
    @Column(columnDefinition = "TEXT", nullable = false)
    private ResumeVariantData data;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
