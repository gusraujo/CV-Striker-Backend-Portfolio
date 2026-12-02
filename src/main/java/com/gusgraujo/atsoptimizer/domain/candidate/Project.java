package com.gusgraujo.atsoptimizer.domain.candidate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

public record Project(

        String name,
        String description,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> technologies
) {}
