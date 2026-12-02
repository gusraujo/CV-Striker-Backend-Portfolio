package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "candidate_experience")
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String company;
    private String role;

    private String startMonth;
    private String startYear;

    private String endMonth;
    private String endYear;

    @ElementCollection
    @CollectionTable(
            name = "experience_descriptions",
            joinColumns = @JoinColumn(name = "experience_id")
    )
    @Column(name = "description", length = 2000)
    private List<String> description = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "experience_technologies",
            joinColumns = @JoinColumn(name = "experience_id")
    )
    @Column(name = "technology")
    private List<String> technologies = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private CandidateEntity candidate;

    public Experience() {}
}