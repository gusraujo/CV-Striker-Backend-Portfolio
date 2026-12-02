package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
@Embeddable
public class Education {

    private String institution;
    private String degree;
    private String fieldOfStudy;
    private String startMonth;
    private String startYear;
    private String endMonth;
    private String endYear;

    protected Education() {
    }

    public Education(String institution, String degree, String fieldOfStudy, String startMonth, String startYear, String endMonth, String endYear) {
        this.institution = institution;
        this.degree = degree;
        this.fieldOfStudy = fieldOfStudy;
        this.startMonth = startMonth;
        this.startYear = startYear;
        this.endMonth = endMonth;
        this.endYear = endYear;
    }
}