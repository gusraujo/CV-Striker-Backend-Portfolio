package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

public record ImprovementOpportunityResponse(
        String title,
        String description,
        String impact,
        String category,
        int priority,
        int confidence,
        String reason,
        java.util.List<String> evidence
) {}
