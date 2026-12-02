package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record CategoryScoreResponse(
        int score,
        List<String> matched,
        List<String> missing
) {}