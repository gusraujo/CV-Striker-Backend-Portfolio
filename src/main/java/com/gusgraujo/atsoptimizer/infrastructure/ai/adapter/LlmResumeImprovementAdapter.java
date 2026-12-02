package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.ResumeImprovementPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.PromptInjectionGuard;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.ResumeImprovementPrompt;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LlmResumeImprovementAdapter implements ResumeImprovementPort {

    private static final Logger log = LoggerFactory.getLogger(LlmResumeImprovementAdapter.class);

    private final AiClient client;
    private final ResumeImprovementPrompt prompt;
    private final ObjectMapper objectMapper;
    private final PromptInjectionGuard injectionGuard;

    @Override
    public ResumeVariantData improve(ResumeVariantData current, MatchRecord matchRecord) {
        String input = buildInput(current, matchRecord);
        String json = client.executeStructured(input, prompt);
        try {
            return objectMapper.readValue(json, ResumeVariantData.class);
        } catch (Exception e) {
            log.error("AiResponseParsingException: type=ResumeVariantData raw_response={}", json);
            throw new AiResponseParsingException("ResumeVariantData", e);
        }
    }

    private String buildInput(ResumeVariantData current, MatchRecord record) {
        try {
            MatchResult r = record.result();

            Map<String, Object> analysis = Map.of(
                    "overallScore", r.overallScore(),
                    "atsScore", r.atsScore(),
                    "keywordGaps", r.keywordGaps(),
                    "suggestions", r.suggestions(),
                    "dealBreakers", r.dealBreakers(),
                    "missingSkills", r.skills().missing(),
                    "missingMustHave", r.mustHave().missing(),
                    "missingExperience", r.experience().missing()
            );

            Map<String, Object> job = Map.of(
                    "title", nullToEmpty(record.jobTitle()),
                    "company", nullToEmpty(record.companyName()),
                    "description", injectionGuard.sanitize(record.jobDescription())
            );

            Map<String, Object> payload = Map.of(
                    "variant", current,
                    "analysis", analysis,
                    "job", job
            );

            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize resume improvement input", e);
        }
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
