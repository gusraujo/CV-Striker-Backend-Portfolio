package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CvProfileDeriveRequest(
    @NotBlank String baseProfileId,
    @NotBlank @Size(max = 60) String name,
    @NotBlank @Size(max = 120) String targetRole,
    @NotBlank @Size(max = 50) String area,
    @NotBlank @Size(max = 30) String seniority,
    @Size(max = 40) List<@Size(max = 80) String> priorityKeywords,
    @Size(max = 50) String templateId,
    @Size(max = 50) String colorId,
    @Size(max = 10) String lang,
    CvProfileStatus status
) {}
