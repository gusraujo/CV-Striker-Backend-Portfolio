package com.gusgraujo.atsoptimizer.domain.candidate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

public record Skills(

        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> technical,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> soft

) {}