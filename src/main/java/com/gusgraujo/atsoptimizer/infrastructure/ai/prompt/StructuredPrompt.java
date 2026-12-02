package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills.PromptSkill;

import java.util.List;
import java.util.Map;

public interface StructuredPrompt {

    String systemPrompt();

    String userPrompt(String input);

    String schemaName();

    Map<String, Object> schema();

    default List<PromptSkill> skills() {
        return List.of();
    }

    default String enrichedSystemPrompt() {
        StringBuilder sb = new StringBuilder(systemPrompt());
        for (PromptSkill skill : skills()) {
            sb.append("\n\n[").append(skill.name()).append("]\n").append(skill.inject());
        }
        return sb.toString();
    }
}
