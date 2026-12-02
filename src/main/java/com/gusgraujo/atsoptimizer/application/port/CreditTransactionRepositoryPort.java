package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;

import java.util.List;

public interface CreditTransactionRepositoryPort {

    CreditTransaction save(CreditTransaction transaction);

    List<CreditTransaction> findByUserId(String userId);

    boolean existsByReferenceId(String referenceId);
}
