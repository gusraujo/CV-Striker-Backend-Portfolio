package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CreditPackageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditPackageJpaRepository extends JpaRepository<CreditPackageEntity, String> {

    List<CreditPackageEntity> findAllByActiveTrue();
}
