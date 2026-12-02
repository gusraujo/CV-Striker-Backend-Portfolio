package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.EmbeddingCacheEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmbeddingCacheJpaRepository extends JpaRepository<EmbeddingCacheEntity, String> {}
