package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CvProfileRequest(
    @NotBlank @Size(max = 60) String name,
    @Size(max = 120) String targetRole,
    @NotBlank @Size(max = 50) String area,
    @NotBlank @Size(max = 30) String seniority,
    @Size(max = 40) List<@Size(max = 80) String> priorityKeywords,
    Boolean isPrimary,
    @Size(max = 50) String templateId,
    @Size(max = 50) String colorId,
    @NotBlank @Size(max = 10) @Pattern(regexp = "(?i)^(PT[_-]BR|EN|ES)$") String lang,
    ResumeVariantData resumeData,
    CvProfileType profileType,
    String baseProfileId,
    CvProfileStatus status,
    String sourceResumeId
) {}
