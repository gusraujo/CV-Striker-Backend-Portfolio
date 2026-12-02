package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;

import java.util.List;
import java.util.Optional;

public interface CreditPackageRepositoryPort {

    List<CreditPackage> findAllActive();

    Optional<CreditPackage> findById(String id);
}
