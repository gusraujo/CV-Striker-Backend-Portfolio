package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.schema.CandidateSchemaFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CandidateExtractionPrompt implements StructuredPrompt {

    private final PromptLoader promptLoader;

    public CandidateExtractionPrompt(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String systemPrompt() {
        return promptLoader.load("candidate-extraction-system");
    }

    @Override
    public String userPrompt(String input) {
        return promptLoader.load("candidate-extraction-user") + input;
    }

    @Override
    public String schemaName() {
        return "cv_schema";
    }

    @Override
    public Map<String, Object> schema() {
        return CandidateSchemaFactory.build();
    }
}
