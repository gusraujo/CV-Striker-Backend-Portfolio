package com.gusgraujo.atsoptimizer.domain.credits;

import java.time.Instant;

public record CreditTransaction(
        String id,
        String userId,
        int amount,
        TransactionType type,
        String referenceId,
        String description,
        Instant createdAt
) {}
