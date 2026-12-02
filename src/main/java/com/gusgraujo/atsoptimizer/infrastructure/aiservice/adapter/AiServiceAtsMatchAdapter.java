package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.AtsMatchPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.CategoryScore;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.RagMetadata;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiJobDescriptionRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiMatchAnalyzeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiMatchAnalyzeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiMatchAnalyzeResponse.AiMatchScore;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Primary
@Component
public class AiServiceAtsMatchAdapter implements AtsMatchPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceAtsMatchAdapter.class);
    static final String MATCH_PATH = "/ai/match/analyze";

    private final AiServiceClient client;
    private final ResumeVariantMapper mapper;

    public AiServiceAtsMatchAdapter(AiServiceClient client, ResumeVariantMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    @Override
    public MatchResult match(Candidate candidate, Job job) {
        String requestId = UUID.randomUUID().toString();
        AiMatchAnalyzeRequest request = new AiMatchAnalyzeRequest(
                requestId,
                mapper.toAiRequest(candidate),
                buildJobRequest(job)
        );
        return executeMatch(request, requestId);
    }

    @Override
    public MatchResult matchResume(Resume resume, PersonalInfo personalInfo, Job job, NlpEnrichment enrichment) {
        String requestId = UUID.randomUUID().toString();
        AiMatchAnalyzeRequest request = new AiMatchAnalyzeRequest(
                requestId,
                mapper.toAiRequest(resume, personalInfo),
                buildJobRequest(job)
        );
        return executeMatch(request, requestId);
    }

    private MatchResult executeMatch(AiMatchAnalyzeRequest request, String requestId) {
        AiMatchAnalyzeResponse response = client.post(MATCH_PATH, request, AiMatchAnalyzeResponse.class);

        if (response == null || response.matchScore() == null) {
            throw new AiResponseParsingException("AiMatchAnalyzeResponse", null);
        }

        return toMatchResult(response, requestId);
    }

    private MatchResult toMatchResult(AiMatchAnalyzeResponse response, String requestId) {
        AiMatchScore score = response.matchScore();
        int pct = score.percentage();
        List<String> missing = response.missingKeywords() != null ? response.missingKeywords() : List.of();
        List<String> recs = response.recommendations() != null ? response.recommendations() : List.of();
        // verdictExplanation é a explicação do LLM exibida ao lado do gauge — sobrescreve o label genérico
        String verdict = response.verdictExplanation() != null && !response.verdictExplanation().isBlank()
                ? response.verdictExplanation()
                : (score.label() != null ? score.label() : "");
        String executiveDiagnosis = response.executiveDiagnosis() != null ? response.executiveDiagnosis() : "";
        String recruiterSummary = response.recruiterSummary() != null ? response.recruiterSummary() : "";
        String atsReading = response.atsReading() != null ? response.atsReading() : "";
        RagMetadata ragMetadata = toRagMetadata(response);

        log.info("ai-service match: requestId={} userId={} score={} label={} verdict_preview='{}' missingKeywords={} hasRecruiterSummary={} hasAtsReading={} ragUsed={} retrievedChunks={}",
                requestId,
                MDC.get("userId") != null ? MDC.get("userId") : "unknown",
                pct, score.label(),
                verdict.length() > 80 ? verdict.substring(0, 80) + "…" : verdict,
                missing.size(),
                !recruiterSummary.isBlank(),
                !atsReading.isBlank(),
                ragMetadata.used(),
                ragMetadata.retrievedChunks());

        AiMatchAnalyzeResponse.AiCategoryScores cs = response.categoryScores();

        return new MatchResult(
                pct,
                pct,
                toCategoryScore(cs != null ? cs.skills() : null),
                toCategoryScore(cs != null ? cs.experience() : null),
                toCategoryScore(cs != null ? cs.education() : null),
                toCategoryScore(cs != null ? cs.languages() : null),
                toCategoryScore(cs != null ? cs.mustHave() : null),
                List.of(),
                recs,
                verdict,
                missing,
                0,
                0,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                0,
                List.of(),
                executiveDiagnosis,
                recruiterSummary,
                atsReading,
                ragMetadata
        );
    }

    private RagMetadata toRagMetadata(AiMatchAnalyzeResponse response) {
        List<String> sources = firstNonEmpty(response.ragSources(), response.retrievedSources());
        return new RagMetadata(
                Boolean.TRUE.equals(response.ragUsed()),
                response.ragCollections() != null ? response.ragCollections() : List.of(),
                sources,
                response.retrievedChunks() != null ? response.retrievedChunks() : sources.size(),
                response.retrievalLatencyMs() != null ? response.retrievalLatencyMs() : 0,
                response.embeddingModel()
        );
    }

    private List<String> firstNonEmpty(List<String> primary, List<String> fallback) {
        if (primary != null && !primary.isEmpty()) {
            return primary;
        }
        return fallback != null ? fallback : List.of();
    }

    private CategoryScore toCategoryScore(AiMatchAnalyzeResponse.AiCategoryScore ai) {
        if (ai == null) return new CategoryScore(0, List.of(), List.of());
        return new CategoryScore(
                ai.score(),
                ai.matched() != null ? ai.matched() : List.of(),
                ai.missing() != null ? ai.missing() : List.of()
        );
    }

    private AiJobDescriptionRequest buildJobRequest(Job job) {
        if (job == null) return null;
        String title = job.role() != null ? nullToEmpty(job.role().jobTitle()) : "";
        String company = job.company() != null ? nullToEmpty(job.company().name()) : "";
        List<String> required = job.requirements() != null ? job.requirements().requiredSkills() : List.of();
        List<String> preferred = job.requirements() != null ? job.requirements().niceToHaveSkills() : List.of();
        String description = buildDescription(job);
        return new AiJobDescriptionRequest(title, company, description, required, preferred);
    }

    private String buildDescription(Job job) {
        if (job.requirements() == null) return "";
        List<String> parts = new java.util.ArrayList<>();

        List<String> responsibilities = job.requirements().responsibilities();
        if (responsibilities != null && !responsibilities.isEmpty()) {
            parts.addAll(responsibilities);
        }
        // Include technologies and niceToHave in description so the Python LLM
        // has full context even when responsibilities are sparse
        List<String> techs = job.requirements().technologies();
        if (techs != null && !techs.isEmpty()) {
            parts.add("Tecnologias: " + String.join(", ", techs));
        }
        List<String> niceToHave = job.requirements().niceToHaveSkills();
        if (niceToHave != null && !niceToHave.isEmpty()) {
            parts.add("Diferenciais: " + String.join(", ", niceToHave));
        }
        return String.join("\n", parts);
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
