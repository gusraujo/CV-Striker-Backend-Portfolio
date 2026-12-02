package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;

import java.util.List;

public record AiOrganizeSkillsResponse(
        String request_id,
        List<AiSkillGroupDto> groups
) {
    public record AiSkillGroupDto(String name, List<String> skills) {}
}
