package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.SkillGroupListConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "resumes")
public class ResumeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @NotBlank
    @Column(nullable = false)
    private String name;

    private String templateId;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @ElementCollection
    @CollectionTable(name = "resume_skills_technical", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "skill")
    private List<String> technicalSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "resume_skills_soft", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "skill")
    private List<String> softSkills = new ArrayList<>();

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeExperience> experiences = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "resume_education", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "education_order")
    private List<Education> education = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "resume_certifications", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "certification")
    private List<String> certifications = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "resume_languages", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "languages_order")
    private List<LanguageEntry> languages = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "resume_projects", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "projects_order")
    private List<Project> projects = new ArrayList<>();

    @Convert(converter = SkillGroupListConverter.class)
    @Column(name = "skill_groups", columnDefinition = "TEXT", nullable = false)
    private List<SkillGroup> skillGroups = new ArrayList<>();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    private Instant pdfImportedAt;

    public ResumeEntity() {}
}
