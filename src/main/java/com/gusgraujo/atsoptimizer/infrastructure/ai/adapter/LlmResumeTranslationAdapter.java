package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.PromptInjectionGuard;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.ResumeTranslationPrompt;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class LlmResumeTranslationAdapter implements ResumeTranslationPort, CvProfileTranslationPort {

    private static final Logger log = LoggerFactory.getLogger(LlmResumeTranslationAdapter.class);

    private final AiClient client;
    private final ResumeTranslationPrompt prompt;
    private final ObjectMapper objectMapper;
    private final PromptInjectionGuard injectionGuard;

    @Override
    public ResumeVariantData translate(ResumeVariantData current, MatchRecord matchRecord, String targetLanguage) {
        String input = buildInput(current, matchRecord, targetLanguage);
        String json = client.executeStructured(input, prompt);
        try {
            return objectMapper.readValue(json, ResumeVariantData.class);
        } catch (Exception e) {
            log.error("AiResponseParsingException: type=ResumeTranslation raw_response={}", json);
            throw new AiResponseParsingException("ResumeTranslation", e);
        }
    }

    @Override
    public ResumeVariantData translateProfile(ResumeVariantData current, String targetLanguage) {
        return translate(current, null, targetLanguage);
    }

    private String buildInput(ResumeVariantData current, MatchRecord record, String targetLanguage) {
        try {
            Map<String, Object> job = record == null ? Map.of() : Map.of(
                    "title", nullToEmpty(record.jobTitle()),
                    "company", nullToEmpty(record.companyName()),
                    "description", injectionGuard.sanitize(record.jobDescription())
            );

            Map<String, Object> payload = Map.of(
                    "targetLanguage", targetLanguage,
                    "variant", current,
                    "job", job
            );

            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize resume translation input", e);
        }
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
