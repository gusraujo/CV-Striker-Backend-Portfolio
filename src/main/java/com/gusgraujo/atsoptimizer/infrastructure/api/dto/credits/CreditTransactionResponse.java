package com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits;

import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;
import com.gusgraujo.atsoptimizer.domain.credits.TransactionType;

import java.time.Instant;

public record CreditTransactionResponse(
        String id,
        int amount,
        TransactionType type,
        String description,
        Instant createdAt
) {
    public static CreditTransactionResponse from(CreditTransaction tx) {
        return new CreditTransactionResponse(tx.id(), tx.amount(), tx.type(), tx.description(), tx.createdAt());
    }
}
