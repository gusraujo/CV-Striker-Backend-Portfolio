package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Embeddable
public class Skills {

    @ElementCollection
    @CollectionTable(
            name = "candidate_technical_skills",
            joinColumns = @JoinColumn(name = "candidate_id")
    )
    @Column(name = "skill")
    private List<String> technical = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "candidate_soft_skills",
            joinColumns = @JoinColumn(name = "candidate_id")
    )
    @Column(name = "skill")
    private List<String> soft = new ArrayList<>();

    public Skills() {}

    public Skills(List<String> technical, List<String> soft) {
        this.technical = technical;
        this.soft = soft;
    }
}