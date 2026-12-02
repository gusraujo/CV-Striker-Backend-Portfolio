package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.AtsMatchPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.CategoryScore;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.AtsMatchPrompt;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class LlmAtsMatchAdapter implements AtsMatchPort {

    private static final Logger log = LoggerFactory.getLogger(LlmAtsMatchAdapter.class);
    private static final int RAW_PAYLOAD_LOG_LIMIT = 2000;

    private final AiClient client;
    private final AtsMatchPrompt prompt;
    private final ObjectMapper objectMapper;

    @Override
    public MatchResult match(Candidate candidate, Job job) {
        String input = serializeToJson(Map.of("candidate", candidate, "job", job));
        return executeMatch(input);
    }

    @Override
    public MatchResult matchResume(Resume resume, PersonalInfo personalInfo, Job job, NlpEnrichment enrichment) {
        String candidateJson = serializeToJson(Map.of(
                "candidate", Map.of(
                        "personalInfo", personalInfo,
                        "summary", resume.summary() != null ? resume.summary() : "",
                        "skills", resume.skills(),
                        "experiences", resume.experiences(),
                        "education", resume.education(),
                        "certifications", resume.certifications(),
                        "languages", resume.languages(),
                        "projects", resume.projects()
                ),
                "job", job
        ));
        String nlpBlock = prompt.nlpContext(enrichment);
        return executeMatch(nlpBlock + "\n\n" + candidateJson);
    }

    private MatchResult executeMatch(String input) {
        String json = client.executeStructured(input, prompt);
        try {
            MatchResult result = objectMapper.readValue(json, MatchResult.class);
            return sanitizeScores(result);
        } catch (Exception e) {
            String truncated = json != null && json.length() > RAW_PAYLOAD_LOG_LIMIT
                    ? json.substring(0, RAW_PAYLOAD_LOG_LIMIT) + "...[truncated]"
                    : json;
            log.error("MatchResult parse failure. raw_payload_preview={}", truncated);
            throw new RuntimeException("Failed to parse MatchResult JSON: " + e.getMessage(), e);
        }
    }

    private MatchResult sanitizeScores(MatchResult r) {
        if (r == null) return null;
        return new MatchResult(
                clamp(r.overallScore()),
                clamp(r.atsScore()),
                sanitizeCategory(r.skills()),
                sanitizeCategory(r.experience()),
                sanitizeCategory(r.education()),
                sanitizeCategory(r.languages()),
                sanitizeCategory(r.mustHave()),
                r.dealBreakers(),
                r.suggestions(),
                r.verdict(),
                r.keywordGaps(),
                clamp(r.parseabilityScore()),
                clamp(r.completenessScore()),
                r.contentQuality(),
                r.seniorityMatch(),
                r.semanticMatch(),
                r.scoreBreakdown(),
                r.scoreDrivers(),
                r.blockingReasons(),
                r.analysisConfidence(),
                r.improvementOpportunities(),
                r.executiveDiagnosis(),
                r.recruiterSummary(),
                r.atsReading()
        );
    }

    private CategoryScore sanitizeCategory(CategoryScore c) {
        if (c == null) return null;
        int clamped = clamp(c.score());
        if (clamped == c.score()) return c;
        log.warn("Clamped CategoryScore from {} to {}", c.score(), clamped);
        return new CategoryScore(clamped, c.matched(), c.missing());
    }

    private int clamp(int value) {
        if (value < 0) { log.warn("Score below 0: {}, clamping to 0", value); return 0; }
        if (value > 100) { log.warn("Score above 100: {}, clamping to 100", value); return 100; }
        return value;
    }

    private String serializeToJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize input for match", e);
        }
    }
}
