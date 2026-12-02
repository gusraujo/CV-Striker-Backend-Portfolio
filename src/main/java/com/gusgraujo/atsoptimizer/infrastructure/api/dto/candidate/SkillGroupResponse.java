package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import java.util.List;

public record SkillGroupResponse(String id, String name, List<String> skills) {}
