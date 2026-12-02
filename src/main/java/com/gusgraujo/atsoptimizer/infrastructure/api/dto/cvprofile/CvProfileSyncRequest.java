package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CvProfileSyncRequest(@NotEmpty List<String> fields) {}
