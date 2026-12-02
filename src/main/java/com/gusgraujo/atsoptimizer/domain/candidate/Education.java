package com.gusgraujo.atsoptimizer.domain.candidate;

public record Education(

        String institution,
        String degree,
        String fieldOfStudy,
        String startMonth,
        String startYear,
        String endMonth,
        String endYear

) {}