package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeVariantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeVariantJpaRepository extends JpaRepository<ResumeVariantEntity, String> {

    Optional<ResumeVariantEntity> findByMatchId(String matchId);

    List<ResumeVariantEntity> findByCandidateId(String candidateId);
}
