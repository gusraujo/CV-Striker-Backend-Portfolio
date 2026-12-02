package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import org.springframework.stereotype.Component;

@Component
public class SenioritySkill implements PromptSkill {

    private final PromptLoader promptLoader;

    public SenioritySkill(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String name() {
        return "seniority";
    }

    @Override
    public String inject() {
        return promptLoader.load("skills/seniority");
    }
}
