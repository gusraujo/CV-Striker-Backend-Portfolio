package com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits;

import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;

import java.math.BigDecimal;

public record CreditPackageResponse(
        String id,
        String name,
        int creditsAmount,
        BigDecimal price,
        boolean highlighted
) {
    public static CreditPackageResponse from(CreditPackage pkg) {
        return new CreditPackageResponse(pkg.id(), pkg.name(), pkg.creditsAmount(), pkg.price(), pkg.highlighted());
    }
}
