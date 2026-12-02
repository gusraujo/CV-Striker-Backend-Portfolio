package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.JobExtractionPort;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.PromptInjectionGuard;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.JobExtractionPrompt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LlmJobExtractionAdapter implements JobExtractionPort {

    private static final Logger log = LoggerFactory.getLogger(LlmJobExtractionAdapter.class);

    private final AiClient client;
    private final JobExtractionPrompt prompt;
    private final ObjectMapper objectMapper;
    private final PromptInjectionGuard injectionGuard;

    public LlmJobExtractionAdapter(AiClient client,
                                      JobExtractionPrompt prompt,
                                      ObjectMapper objectMapper,
                                      PromptInjectionGuard injectionGuard) {
        this.client = client;
        this.prompt = prompt;
        this.objectMapper = objectMapper;
        this.injectionGuard = injectionGuard;
    }

    @Override
    public Job extract(String rawText) {
        String json = client.executeStructured(injectionGuard.sanitize(rawText), prompt);
        try {
            return objectMapper.readValue(json, Job.class);
        } catch (Exception e) {
            log.error("AiResponseParsingException: type=Job raw_response={}", json);
            throw new AiResponseParsingException("Job", e);
        }
    }
}