package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills.CareerSkillsRecommendationsSkill;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills.PromptSkill;
import com.gusgraujo.atsoptimizer.infrastructure.ai.schema.LinkedInOptimizationSchemaFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class LinkedInOptimizationPrompt implements StructuredPrompt {

    private final PromptLoader promptLoader;
    private final CareerSkillsRecommendationsSkill careerSkillsRecommendations;

    public LinkedInOptimizationPrompt(PromptLoader promptLoader,
                                      CareerSkillsRecommendationsSkill careerSkillsRecommendations) {
        this.promptLoader = promptLoader;
        this.careerSkillsRecommendations = careerSkillsRecommendations;
    }

    @Override
    public List<PromptSkill> skills() {
        return List.of(careerSkillsRecommendations);
    }

    @Override
    public String systemPrompt() {
        return promptLoader.load("linkedin-optimization-system");
    }

    @Override
    public String userPrompt(String input) {
        return promptLoader.load("linkedin-optimization-user") + input;
    }

    @Override
    public String schemaName() {
        return "linkedin_optimization_schema";
    }

    @Override
    public Map<String, Object> schema() {
        return LinkedInOptimizationSchemaFactory.build();
    }
}
