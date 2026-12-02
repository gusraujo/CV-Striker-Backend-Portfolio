package com.gusgraujo.atsoptimizer.domain.credits;

import java.math.BigDecimal;

public record CreditPackage(
        String id,
        String name,
        int creditsAmount,
        BigDecimal price,
        boolean active,
        boolean highlighted
) {}
