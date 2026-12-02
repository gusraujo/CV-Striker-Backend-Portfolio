package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.PromptInjectionGuard;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.CandidateExtractionPrompt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LlmCandidateExtractionAdapter implements CandidateExtractionPort {

    private static final Logger log = LoggerFactory.getLogger(LlmCandidateExtractionAdapter.class);

    private final AiClient client;
    private final CandidateExtractionPrompt prompt;
    private final ObjectMapper objectMapper;
    private final PromptInjectionGuard injectionGuard;

    public LlmCandidateExtractionAdapter(AiClient client,
                                            CandidateExtractionPrompt prompt,
                                            ObjectMapper objectMapper,
                                            PromptInjectionGuard injectionGuard) {
        this.client = client;
        this.prompt = prompt;
        this.objectMapper = objectMapper;
        this.injectionGuard = injectionGuard;
    }

    @Override
    public Candidate extractFromText(String rawText) {

        String json = client.executeStructured(injectionGuard.sanitize(rawText), prompt);

        try {
            return objectMapper.readValue(json, Candidate.class);
        } catch (Exception e) {
            log.error("AiResponseParsingException: type=Candidate raw_response={}", json);
            throw new AiResponseParsingException("Candidate", e);
        }
    }
}