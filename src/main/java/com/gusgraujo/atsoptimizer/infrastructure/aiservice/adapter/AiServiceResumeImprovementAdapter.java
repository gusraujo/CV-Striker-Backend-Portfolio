package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.ResumeImprovementPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiImproveResumeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiImproveResumeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Primary
@Component
public class AiServiceResumeImprovementAdapter implements ResumeImprovementPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceResumeImprovementAdapter.class);
    static final String IMPROVE_PATH = "/ai/resume/improve";

    private final AiServiceClient client;
    private final ResumeVariantMapper mapper;

    public AiServiceResumeImprovementAdapter(AiServiceClient client, ResumeVariantMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    @Override
    public ResumeVariantData improve(ResumeVariantData current, MatchRecord matchRecord) {
        String requestId = UUID.randomUUID().toString();
        String userId = MDC.get("userId");

        AiImproveResumeRequest request = new AiImproveResumeRequest(
                requestId,
                userId != null ? userId : "unknown",
                mapper.toAiRequest(current, userId),
                buildMatchResult(matchRecord),
                matchRecord != null ? nullToEmpty(matchRecord.jobTitle()) : "",
                matchRecord != null ? nullToEmpty(matchRecord.companyName()) : "",
                List.of(),
                List.of()
        );

        AiImproveResumeResponse response = client.post(IMPROVE_PATH, request, AiImproveResumeResponse.class);

        if (response == null || response.improved() == null) {
            throw new AiResponseParsingException("AiImproveResumeResponse", null);
        }

        log.info("ai-service improve: requestId={}", requestId);

        return mapper.fromVariant(response.improved(), current);
    }

    private Map<String, Object> buildMatchResult(MatchRecord record) {
        if (record == null) return Map.of();
        return Map.of(
                "jobTitle", nullToEmpty(record.jobTitle()),
                "companyName", nullToEmpty(record.companyName()),
                "jobDescription", nullToEmpty(record.jobDescription())
        );
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
