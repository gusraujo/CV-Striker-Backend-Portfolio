package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import com.gusgraujo.atsoptimizer.infrastructure.analysis.AtsPreAnalyzer;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MatchRequest(
        String resumeId,
        String cvProfileId,
        @NotBlank @Size(max = 15_000, message = "Job description must not exceed 15000 characters") String jobDescription,
        AtsPreAnalyzer.AtsPreviewResult preAnalysis
) {
    public MatchRequest(String resumeId, String jobDescription, AtsPreAnalyzer.AtsPreviewResult preAnalysis) {
        this(resumeId, null, jobDescription, preAnalysis);
    }

    @AssertTrue(message = "resumeId or cvProfileId is required")
    public boolean hasAnalysisSource() {
        return hasText(resumeId) || hasText(cvProfileId);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
