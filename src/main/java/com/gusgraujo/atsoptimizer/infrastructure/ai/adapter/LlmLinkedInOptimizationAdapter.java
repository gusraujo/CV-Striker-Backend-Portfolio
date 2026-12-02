package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.LinkedInOptimizationPort;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.PromptInjectionGuard;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.LinkedInOptimizationPrompt;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LlmLinkedInOptimizationAdapter implements LinkedInOptimizationPort {

    private static final Logger log = LoggerFactory.getLogger(LlmLinkedInOptimizationAdapter.class);

    private final AiClient client;
    private final LinkedInOptimizationPrompt prompt;
    private final ObjectMapper objectMapper;
    private final PromptInjectionGuard injectionGuard;

    @Override
    public LinkedInAnalysisResult analyze(String profileText) {
        String sanitized = injectionGuard.sanitize(profileText);
        String json = client.executeStructured(sanitized, prompt);
        try {
            return objectMapper.readValue(json, LinkedInAnalysisResult.class);
        } catch (Exception e) {
            log.error("AiResponseParsingException: type=LinkedInAnalysisResult raw_response={}", json);
            throw new AiResponseParsingException("LinkedInAnalysisResult", e);
        }
    }
}
