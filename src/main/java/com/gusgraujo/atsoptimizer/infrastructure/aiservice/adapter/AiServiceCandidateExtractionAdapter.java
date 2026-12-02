package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractCandidateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractCandidateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Primary
@Component
public class AiServiceCandidateExtractionAdapter implements CandidateExtractionPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceCandidateExtractionAdapter.class);
    static final String EXTRACT_PATH = "/ai/extract/candidate";

    private final AiServiceClient client;

    public AiServiceCandidateExtractionAdapter(AiServiceClient client) {
        this.client = client;
    }

    @Override
    public Candidate extractFromText(String rawText) {
        String requestId = UUID.randomUUID().toString();
        String userId = resolveUserId();

        AiExtractCandidateRequest request = new AiExtractCandidateRequest(requestId, userId, rawText);
        AiExtractCandidateResponse response = client.post(EXTRACT_PATH, request, AiExtractCandidateResponse.class);

        if (response == null || response.candidate() == null) {
            throw new AiResponseParsingException("AiExtractCandidateResponse", null);
        }

        log.info("ai-service extract-candidate: requestId={} ragUsed={}", requestId, response.ragUsed());

        return response.candidate();
    }

    private String resolveUserId() {
        String userId = MDC.get("userId");
        return StringUtils.hasText(userId) ? userId : "unknown";
    }
}
