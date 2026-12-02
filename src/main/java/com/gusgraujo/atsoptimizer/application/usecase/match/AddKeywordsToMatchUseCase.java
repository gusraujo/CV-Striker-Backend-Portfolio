package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddKeywordsToMatchUseCase {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeVariantRepositoryPort variantRepository;

    @Transactional
    public ResumeVariant execute(String matchId, List<String> keywords) {
        MatchRecord matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));

        if (matchRecord.keywordsAdded()) {
            throw new IllegalStateException("Keywords already added");
        }

        ResumeVariant existing = variantRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResumeVariantNotFoundException(matchId));

        ResumeVariantData updatedData = addKeywordsToData(existing.data(), keywords);

        ResumeVariant updatedVariant = new ResumeVariant(
                existing.id(),
                existing.matchId(),
                existing.candidateId(),
                updatedData,
                existing.improvedData(),
                existing.improvedAt(),
                existing.createdAt(),
                null
        );

        ResumeVariant savedVariant = variantRepository.update(updatedVariant);

        MatchRecord updatedMatch = new MatchRecord(
                matchRecord.id(),
                matchRecord.candidateId(),
                matchRecord.resumeId(),
                matchRecord.cvProfileId(),
                matchRecord.jobDescription(),
                matchRecord.jobDescriptionHash(),
                matchRecord.jobTitle(),
                matchRecord.companyName(),
                matchRecord.result(),
                matchRecord.status(),
                true,
                matchRecord.createdAt(),
                null,
                matchRecord.pipelineVersion()
        );

        matchRecordRepository.update(updatedMatch);

        return savedVariant;
    }

    private ResumeVariantData addKeywordsToData(ResumeVariantData data, List<String> keywords) {
        Skills existing = data.skills();
        List<String> currentTechnical = existing != null && existing.technical() != null
                ? existing.technical()
                : List.of();

        LinkedHashSet<String> merged = new LinkedHashSet<>(currentTechnical);
        merged.addAll(keywords);

        Skills updatedSkills = new Skills(new ArrayList<>(merged), existing != null ? existing.soft() : List.of());

        return new ResumeVariantData(
                data.summary(),
                updatedSkills,
                data.experiences(),
                data.education(),
                data.certifications(),
                data.awards(),
                data.languages(),
                data.projects()
        );
    }
}
