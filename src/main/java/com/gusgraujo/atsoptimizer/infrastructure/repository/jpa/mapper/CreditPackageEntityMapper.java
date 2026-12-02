package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CreditPackageEntity;
import org.springframework.stereotype.Component;

@Component
public class CreditPackageEntityMapper {

    public CreditPackage toDomain(CreditPackageEntity entity) {
        return new CreditPackage(
                entity.getId(),
                entity.getName(),
                entity.getCreditsAmount(),
                entity.getPrice(),
                entity.isActive(),
                entity.isHighlighted()
        );
    }
}
