package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;

import java.util.Optional;

public interface ResumeTranslationRepositoryPort {

    ResumeTranslation save(ResumeTranslation translation);

    ResumeTranslation update(ResumeTranslation translation);

    Optional<ResumeTranslation> findByMatchIdAndTargetLanguage(String matchId, String targetLanguage);
}
