package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
@Embeddable
public class LanguageEntry {

    @Column(name = "language")
    private String name;

    private String level;

    protected LanguageEntry() {}

    public LanguageEntry(String name, String level) {
        this.name = name;
        this.level = level;
    }
}
