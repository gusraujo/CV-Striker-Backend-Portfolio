package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CreditTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditTransactionJpaRepository extends JpaRepository<CreditTransactionEntity, String> {

    List<CreditTransactionEntity> findAllByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsByReferenceId(String referenceId);
}
