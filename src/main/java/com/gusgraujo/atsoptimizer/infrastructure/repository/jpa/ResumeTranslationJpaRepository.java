package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResumeTranslationJpaRepository extends JpaRepository<ResumeTranslationEntity, String> {

    Optional<ResumeTranslationEntity> findByMatchIdAndTargetLanguage(String matchId, String targetLanguage);
}
