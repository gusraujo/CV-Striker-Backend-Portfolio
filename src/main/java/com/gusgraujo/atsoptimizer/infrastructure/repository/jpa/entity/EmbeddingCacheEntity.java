package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "embedding_cache")
public class EmbeddingCacheEntity {

    @Id
    @Column(name = "cache_key", length = 64)
    private String cacheKey;

    @Column(columnDefinition = "text", nullable = false)
    private String vector;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
