package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AddKeywordsRequest(
        @NotEmpty List<String> keywords
) {}
