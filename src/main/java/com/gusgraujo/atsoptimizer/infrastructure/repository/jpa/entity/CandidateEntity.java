package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.candidate.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "candidates")
public class CandidateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Embedded
    @NotNull
    private PersonalInfo personalInfo;

    @Column(length = 3000)
    private String summary;

    @Embedded
    @NotNull
    private Skills skills;

    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Experience> experiences = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "candidate_education", joinColumns = @JoinColumn(name = "candidate_id"))
    private List<Education> education = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "candidate_certifications", joinColumns = @JoinColumn(name = "candidate_id"))
    @Column(name = "certification")
    private List<String> certifications = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "candidate_awards", joinColumns = @JoinColumn(name = "candidate_id"))
    @Column(name = "award")
    private List<String> awards = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "candidate_languages", joinColumns = @JoinColumn(name = "candidate_id"))
    private List<LanguageEntry> languages = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "candidate_projects", joinColumns = @JoinColumn(name = "candidate_id"))
    private List<Project> projects = new ArrayList<>();

    @Column(name = "raw_cv_text", columnDefinition = "TEXT")
    private String rawCvText;

    private String userId;

    @Column(length = 100)
    private String label;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public CandidateEntity() {
    }

    public CandidateEntity(
            PersonalInfo personalInfo,
            String summary,
            Skills skills
    ) {
        this.personalInfo = personalInfo;
        this.summary = summary;
        this.skills = skills;
    }

}