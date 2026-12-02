package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.LinkedInOptimizationPort;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiLinkedInAnalyzeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiLinkedInAnalyzeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Primary
@Component
public class AiServiceLinkedInAdapter implements LinkedInOptimizationPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceLinkedInAdapter.class);
    static final String ANALYZE_PATH = "/ai/linkedin/analyze";

    private final AiServiceClient client;

    public AiServiceLinkedInAdapter(AiServiceClient client) {
        this.client = client;
    }

    @Override
    public LinkedInAnalysisResult analyze(String profileText) {
        String requestId = UUID.randomUUID().toString();
        String userId = resolveUserId();

        AiLinkedInAnalyzeRequest request = new AiLinkedInAnalyzeRequest(requestId, userId, profileText);
        AiLinkedInAnalyzeResponse response = client.post(ANALYZE_PATH, request, AiLinkedInAnalyzeResponse.class);

        if (response == null || response.analysis() == null) {
            throw new AiResponseParsingException("AiLinkedInAnalyzeResponse", null);
        }

        log.info("ai-service linkedin: requestId={} score={} ragUsed={}",
                requestId, response.analysis().overallScore(), response.ragUsed());

        return response.analysis();
    }

    private String resolveUserId() {
        String userId = MDC.get("userId");
        return StringUtils.hasText(userId) ? userId : "unknown";
    }
}
