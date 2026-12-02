package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter.StringListConverter;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@EqualsAndHashCode
@Embeddable
public class Project {

    private String name;

    @Column(length = 2000)
    private String description;

    @Convert(converter = StringListConverter.class)
    @Column(name = "technologies", columnDefinition = "TEXT")
    private List<String> technologies;

    protected Project() {
        this.technologies = new ArrayList<>();
    }

    public Project(String name, String description, List<String> technologies) {
        this.name = name;
        this.description = description;
        this.technologies = technologies != null ? technologies : List.of();
    }
}