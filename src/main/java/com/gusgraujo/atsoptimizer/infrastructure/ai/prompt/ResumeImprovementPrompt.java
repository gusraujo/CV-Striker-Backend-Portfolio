package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.schema.ResumeImprovementSchemaFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ResumeImprovementPrompt implements StructuredPrompt {

    private final PromptLoader promptLoader;

    public ResumeImprovementPrompt(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String systemPrompt() {
        return promptLoader.load("resume-improvement-system");
    }

    @Override
    public String userPrompt(String input) {
        return promptLoader.load("resume-improvement-user") + input;
    }

    @Override
    public String schemaName() {
        return "resume_improvement_schema";
    }

    @Override
    public Map<String, Object> schema() {
        return ResumeImprovementSchemaFactory.build();
    }
}
