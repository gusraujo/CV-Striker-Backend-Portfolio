package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import java.time.LocalDate;
import java.util.List;

public record JobResultDTO(
        String title,
        String company,
        String location,
        String url,
        String source,
        LocalDate postedAt,
        String descriptionSnippet,
        String employmentType,
        String seniority,
        Boolean isRemote,
        int matchScore,
        List<String> matchReasons,
        List<String> matchGaps,
        String scoringMode
) {}
