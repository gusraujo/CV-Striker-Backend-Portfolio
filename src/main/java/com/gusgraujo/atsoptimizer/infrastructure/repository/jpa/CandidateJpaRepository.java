package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CandidateEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateJpaRepository extends JpaRepository<CandidateEntity, String> {

    @EntityGraph(attributePaths = "experiences")
    Optional<CandidateEntity> findById(String id);

    @EntityGraph(attributePaths = "experiences")
    List<CandidateEntity> findAllByUserId(String userId);
}
