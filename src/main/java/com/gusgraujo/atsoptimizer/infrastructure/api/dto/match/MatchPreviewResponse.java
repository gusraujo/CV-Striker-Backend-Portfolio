package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.util.List;

public record MatchPreviewResponse(
        int estimatedScore,
        List<String> keywordsFound,
        List<String> keywordsMissing,
        double matchPercentage,
        int tokenCount,
        String recommendation
) {}
