package com.gusgraujo.atsoptimizer.application.usecase.credits;

import com.gusgraujo.atsoptimizer.application.port.CreditPackageRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetCreditPackagesUseCase {

    private final CreditPackageRepositoryPort creditPackageRepository;

    public List<CreditPackage> execute() {
        return creditPackageRepository.findAllActive();
    }
}
