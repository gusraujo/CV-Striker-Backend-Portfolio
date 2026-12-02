package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CreditTransactionEntity;
import org.springframework.stereotype.Component;

@Component
public class CreditTransactionEntityMapper {

    public CreditTransaction toDomain(CreditTransactionEntity entity) {
        return new CreditTransaction(
                entity.getId(),
                entity.getUserId(),
                entity.getAmount(),
                entity.getType(),
                entity.getReferenceId(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }

    public CreditTransactionEntity toEntity(CreditTransaction tx) {
        CreditTransactionEntity entity = new CreditTransactionEntity();
        entity.setUserId(tx.userId());
        entity.setAmount(tx.amount());
        entity.setType(tx.type());
        entity.setReferenceId(tx.referenceId());
        entity.setDescription(tx.description());
        return entity;
    }
}
