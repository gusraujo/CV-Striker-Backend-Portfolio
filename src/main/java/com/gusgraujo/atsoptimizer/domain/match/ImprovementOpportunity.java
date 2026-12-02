package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ImprovementOpportunity(
        String title,
        String description,
        String impact,       // ALTA | MEDIA | BAIXA
        String category,     // ATS | FORMATO | CONTEUDO | EXPERIENCIA
        int priority,
        int confidence,
        String reason,
        List<String> evidence
) {
    public ImprovementOpportunity {
        title = title == null ? "" : title;
        description = description == null ? "" : description;
        impact = impact == null ? "MEDIA" : impact;
        category = category == null ? "FORMATO" : category;
        priority = Math.max(priority, 0);
        confidence = Math.max(0, Math.min(100, confidence));
        reason = reason == null ? "" : reason;
        evidence = evidence == null ? List.of() : List.copyOf(evidence);
    }
}
