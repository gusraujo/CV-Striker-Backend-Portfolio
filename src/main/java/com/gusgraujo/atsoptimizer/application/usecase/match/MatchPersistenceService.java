package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.MatchStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/**
 * Persiste o resultado do match de forma atômica: match record + variant
 * em uma única transação.
 */
@Service
@RequiredArgsConstructor
public class MatchPersistenceService {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeVariantRepositoryPort variantRepository;
    private final CvProfileRepositoryPort cvProfileRepository;

    @Transactional
    public MatchRecord persist(
            String userId,
            String resumeId,
            String jobDescription,
            String jobHash,
            String jobTitle,
            String companyName,
            MatchResult result,
            ResumeVariantData variantData,
            String pipelineVersion) {
        return persist(
                userId, resumeId, jobDescription, jobHash, jobTitle, companyName,
                result, variantData, pipelineVersion, null);
    }

    @Transactional
    public MatchRecord persist(
            String userId,
            String resumeId,
            String jobDescription,
            String jobHash,
            String jobTitle,
            String companyName,
            MatchResult result,
            ResumeVariantData variantData,
            String pipelineVersion,
            String cvProfileId) {

        MatchRecord record = new MatchRecord(
                null, null, resumeId, cvProfileId, jobDescription, jobHash,
                jobTitle, companyName, result, MatchStatus.CURRENT,
                false, null, null, pipelineVersion);

        MatchRecord saved = matchRecordRepository.save(record);

        variantRepository.save(new ResumeVariant(
                null, saved.id(), null, variantData, null, null, null, null));

        if (cvProfileId != null && !cvProfileId.isBlank()) {
            cvProfileRepository.touchLastUsedAt(cvProfileId, Instant.now());
        }

        return saved;
    }
}
