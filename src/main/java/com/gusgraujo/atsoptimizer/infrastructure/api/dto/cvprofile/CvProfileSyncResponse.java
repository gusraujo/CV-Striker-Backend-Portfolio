package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import java.util.List;

public record CvProfileSyncResponse(
    List<String> fields,
    ResumeVariantData before,
    ResumeVariantData after,
    boolean dryRun,
    int syncedBaseVersion
) {}
