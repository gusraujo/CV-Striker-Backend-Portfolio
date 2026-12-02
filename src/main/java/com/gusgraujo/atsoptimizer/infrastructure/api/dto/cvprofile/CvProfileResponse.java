package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileDerivationType;
import java.time.Instant;
import java.util.List;

public record CvProfileResponse(
    String id,
    CvProfileType profileType,
    String baseProfileId,
    CvProfileStatus status,
    CvProfileDerivationType derivationType,
    String sourceResumeId,
    int baseVersion,
    int syncedBaseVersion,
    boolean isOutdated,
    List<String> outdatedFields,
    String name,
    String targetRole,
    String area,
    String seniority,
    List<String> priorityKeywords,
    boolean isPrimary,
    String templateId,
    String colorId,
    String lang,
    ResumeVariantData resumeData,
    Instant lastUsedAt,
    Instant archivedAt,
    Instant createdAt,
    Instant updatedAt
) {}
