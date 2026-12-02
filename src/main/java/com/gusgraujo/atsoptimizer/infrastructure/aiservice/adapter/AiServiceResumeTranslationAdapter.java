package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiTranslateResumeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiTranslateResumeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Primary
@Component
public class AiServiceResumeTranslationAdapter implements ResumeTranslationPort, CvProfileTranslationPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceResumeTranslationAdapter.class);
    static final String TRANSLATE_PATH = "/ai/resume/translate";

    private final AiServiceClient client;
    private final ResumeVariantMapper mapper;

    public AiServiceResumeTranslationAdapter(AiServiceClient client, ResumeVariantMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    @Override
    public ResumeVariantData translate(ResumeVariantData current, MatchRecord matchRecord,
                                       String targetLanguage) {
        return translate(current, targetLanguage, buildJobContext(matchRecord));
    }

    @Override
    public ResumeVariantData translateProfile(ResumeVariantData current, String targetLanguage) {
        return translate(current, targetLanguage, "");
    }

    private ResumeVariantData translate(ResumeVariantData current, String targetLanguage, String jobContext) {
        String requestId = UUID.randomUUID().toString();
        String userId = MDC.get("userId");
        String aiLanguage = mapLanguageCode(targetLanguage);

        AiTranslateResumeRequest request = new AiTranslateResumeRequest(
                requestId,
                userId != null ? userId : "unknown",
                mapper.toAiRequest(current, userId),
                aiLanguage,
                jobContext
        );

        AiTranslateResumeResponse response = client.post(TRANSLATE_PATH, request, AiTranslateResumeResponse.class);

        if (response == null || response.translated() == null) {
            throw new AiResponseParsingException("AiTranslateResumeResponse", null);
        }

        log.info("ai-service translate: requestId={} targetLanguage={}", requestId, aiLanguage);

        return mapper.fromVariant(response.translated(), current);
    }

    private String buildJobContext(MatchRecord record) {
        if (record == null) return "";
        StringBuilder sb = new StringBuilder();
        if (record.jobTitle() != null && !record.jobTitle().isBlank()) {
            sb.append(record.jobTitle());
        }
        if (record.companyName() != null && !record.companyName().isBlank()) {
            sb.append(" at ").append(record.companyName());
        }
        return sb.toString();
    }

    private String mapLanguageCode(String code) {
        if (code == null) return "PT_BR";
        return switch (code.toUpperCase()) {
            case "EN" -> "EN";
            case "ES" -> "ES";
            default -> "PT_BR";
        };
    }
}
