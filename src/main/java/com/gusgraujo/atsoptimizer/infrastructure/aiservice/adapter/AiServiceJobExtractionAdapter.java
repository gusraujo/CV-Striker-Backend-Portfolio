package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.JobExtractionPort;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractJobRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiExtractJobResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Primary
@Component
public class AiServiceJobExtractionAdapter implements JobExtractionPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceJobExtractionAdapter.class);
    static final String EXTRACT_PATH = "/ai/extract/job";

    private final AiServiceClient client;

    public AiServiceJobExtractionAdapter(AiServiceClient client) {
        this.client = client;
    }

    @Override
    public Job extract(String rawText) {
        String requestId = UUID.randomUUID().toString();
        String userId = resolveUserId();

        AiExtractJobRequest request = new AiExtractJobRequest(requestId, userId, rawText);
        AiExtractJobResponse response = client.post(EXTRACT_PATH, request, AiExtractJobResponse.class);

        if (response == null || response.job() == null) {
            throw new AiResponseParsingException("AiExtractJobResponse", null);
        }

        log.info("ai-service extract-job: requestId={} ragUsed={}", requestId, response.ragUsed());

        return response.job();
    }

    private String resolveUserId() {
        String userId = MDC.get("userId");
        return StringUtils.hasText(userId) ? userId : "unknown";
    }
}
