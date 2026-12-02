package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.CreditTransactionRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.CreditTransactionJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.CreditTransactionEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CreditTransactionRepositoryAdapter implements CreditTransactionRepositoryPort {

    private final CreditTransactionJpaRepository jpaRepository;
    private final CreditTransactionEntityMapper mapper;

    @Override
    public CreditTransaction save(CreditTransaction transaction) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(transaction)));
    }

    @Override
    public List<CreditTransaction> findByUserId(String userId) {
        return jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByReferenceId(String referenceId) {
        return jpaRepository.existsByReferenceId(referenceId);
    }
}
