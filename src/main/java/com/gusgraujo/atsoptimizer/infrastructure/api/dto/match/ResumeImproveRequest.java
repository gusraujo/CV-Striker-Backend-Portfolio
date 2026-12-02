package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

/**
 * Corpo opcional do POST /match/{matchId}/resume/improve.
 * {@code regenerate=false} (padrão) devolve a melhoria em cache sem consumir cota;
 * {@code regenerate=true} força uma nova geração e consome uma melhoria mensal.
 */
public record ResumeImproveRequest(
        boolean regenerate
) {}
