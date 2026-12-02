package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import java.util.List;

public record ProjectResponse(

        String name,
        String description,
        List<String> technologies
) {
}
