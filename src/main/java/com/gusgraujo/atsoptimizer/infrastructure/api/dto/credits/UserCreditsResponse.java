package com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits;

import java.util.List;

public record UserCreditsResponse(
        int credits,
        List<CreditTransactionResponse> transactions
) {}
