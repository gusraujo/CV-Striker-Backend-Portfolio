package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import org.springframework.stereotype.Component;

@Component
public class IndustryContextSkill implements PromptSkill {

    private final PromptLoader promptLoader;

    public IndustryContextSkill(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String name() {
        return "industry_context";
    }

    @Override
    public String inject() {
        return promptLoader.load("skills/industry-context");
    }
}
