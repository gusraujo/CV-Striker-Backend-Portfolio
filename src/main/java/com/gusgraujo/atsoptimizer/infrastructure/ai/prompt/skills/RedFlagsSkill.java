package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.PromptLoader;
import org.springframework.stereotype.Component;

@Component
public class RedFlagsSkill implements PromptSkill {

    private final PromptLoader promptLoader;

    public RedFlagsSkill(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String name() {
        return "red_flags";
    }

    @Override
    public String inject() {
        return promptLoader.load("skills/red-flags");
    }
}
