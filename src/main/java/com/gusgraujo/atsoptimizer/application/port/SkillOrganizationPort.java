package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;

import java.util.List;

public interface SkillOrganizationPort {
    List<SkillGroup> organize(List<String> skills, String context, String userId);
}
