package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import org.springframework.stereotype.Component;

@Component
public class TechSynonymsSkill implements PromptSkill {

    private final PromptLoader promptLoader;

    public TechSynonymsSkill(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String name() {
        return "tech_synonyms";
    }

    @Override
    public String inject() {
        return promptLoader.load("skills/tech-synonyms");
    }
}
