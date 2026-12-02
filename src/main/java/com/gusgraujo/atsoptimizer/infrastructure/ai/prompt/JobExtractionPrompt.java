package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.schema.JobSchemaFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class JobExtractionPrompt implements StructuredPrompt {

    private final PromptLoader promptLoader;

    public JobExtractionPrompt(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    @Override
    public String systemPrompt() {
        return promptLoader.load("job-extraction-system");
    }

    @Override
    public String userPrompt(String input) {
        return promptLoader.load("job-extraction-user") + input;
    }

    @Override
    public String schemaName() {
        return "job_schema";
    }

    @Override
    public Map<String, Object> schema() {
        return JobSchemaFactory.build();
    }
}
