package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import org.springframework.stereotype.Component;

@Component
public class CareerSkillsRecommendationsSkill implements PromptSkill {

    private final PromptLoader promptLoader;

    public CareerSkillsRecommendationsSkill(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String name() {
        return "career-skills-recommendations";
    }

    @Override
    public String inject() {
        return promptLoader.load("skills/career-skills-recommendations");
    }
}
