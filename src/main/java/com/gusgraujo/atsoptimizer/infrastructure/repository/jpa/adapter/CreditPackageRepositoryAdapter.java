package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.CreditPackageRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.CreditPackageJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.CreditPackageEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CreditPackageRepositoryAdapter implements CreditPackageRepositoryPort {

    private final CreditPackageJpaRepository jpaRepository;
    private final CreditPackageEntityMapper mapper;

    @Override
    public List<CreditPackage> findAllActive() {
        return jpaRepository.findAllByActiveTrue().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<CreditPackage> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }
}
