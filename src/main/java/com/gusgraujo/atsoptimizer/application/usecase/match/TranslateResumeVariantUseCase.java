package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TranslateResumeVariantUseCase {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeVariantRepositoryPort variantRepository;
    private final ResumeTranslationRepositoryPort translationRepository;
    private final ResumeTranslationPort resumeTranslationPort;
    private final PlanEntitlementService planEntitlementService;

    @Transactional
    public ResumeTranslation execute(String matchId, String targetLanguage, boolean regenerate, User user) {
        Objects.requireNonNull(user, "user must not be null");
        planEntitlementService.requirePro(user.id(), "Traduzir o curriculo");
        String normalizedLanguage = normalizeLanguage(targetLanguage);

        if (!regenerate) {
            var cached = translationRepository.findByMatchIdAndTargetLanguage(matchId, normalizedLanguage);
            if (cached.isPresent()) {
                return cached.get();
            }
        }

        MatchRecord matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));
        ResumeVariant existing = variantRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResumeVariantNotFoundException(matchId));

        ResumeVariantData sourceData = existing.improvedData() != null
                ? mergeWithOriginal(existing.data(), existing.improvedData())
                : existing.data();
        ResumeVariantData translated = resumeTranslationPort.translate(sourceData, matchRecord, normalizedLanguage);
        ResumeTranslation translation = new ResumeTranslation(
                null, matchId, normalizedLanguage, translated, null, null
        );

        if (regenerate) {
            return translationRepository.findByMatchIdAndTargetLanguage(matchId, normalizedLanguage)
                    .map(existingTranslation -> translationRepository.update(new ResumeTranslation(
                            existingTranslation.id(),
                            matchId,
                            normalizedLanguage,
                            translated,
                            existingTranslation.createdAt(),
                            existingTranslation.updatedAt()
                    )))
                    .orElseGet(() -> translationRepository.save(translation));
        }

        return translationRepository.save(translation);
    }

    private ResumeVariantData mergeWithOriginal(ResumeVariantData original, ResumeVariantData improved) {
        return new ResumeVariantData(
                improved.summary() != null ? improved.summary() : original.summary(),
                improved.skills() != null ? improved.skills() : original.skills(),
                (improved.experiences() != null && !improved.experiences().isEmpty()) ? improved.experiences() : original.experiences(),
                (improved.education() != null && !improved.education().isEmpty()) ? improved.education() : original.education(),
                (improved.certifications() != null && !improved.certifications().isEmpty()) ? improved.certifications() : original.certifications(),
                (improved.awards() != null && !improved.awards().isEmpty()) ? improved.awards() : original.awards(),
                (improved.languages() != null && !improved.languages().isEmpty()) ? improved.languages() : original.languages(),
                (improved.projects() != null && !improved.projects().isEmpty()) ? improved.projects() : original.projects()
        );
    }

    private String normalizeLanguage(String targetLanguage) {
        String normalized = targetLanguage == null ? "" : targetLanguage.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("EN") && !normalized.equals("ES")) {
            throw new IllegalArgumentException("Idioma de destino invalido. Use EN ou ES.");
        }
        return normalized;
    }
}
