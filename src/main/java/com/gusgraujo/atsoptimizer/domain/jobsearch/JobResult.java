package com.gusgraujo.atsoptimizer.domain.jobsearch;

import java.time.LocalDate;
import java.util.List;

public record JobResult(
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
) {
    public JobResult {
        matchReasons = matchReasons == null ? List.of() : List.copyOf(matchReasons);
        matchGaps = matchGaps == null ? List.of() : List.copyOf(matchGaps);
        scoringMode = scoringMode == null || scoringMode.isBlank() ? "heuristic" : scoringMode;
    }
}
