package com.gusgraujo.atsoptimizer.domain.candidate;

import java.util.List;

public record CvParseabilityHints(
        int score,
        List<String> warnings
) {}
