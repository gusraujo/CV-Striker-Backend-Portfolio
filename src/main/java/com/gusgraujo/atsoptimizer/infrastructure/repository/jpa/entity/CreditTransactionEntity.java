package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import com.gusgraujo.atsoptimizer.domain.credits.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "credit_transactions")
public class CreditTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    private String referenceId;

    private String description;

    @CreationTimestamp
    private Instant createdAt;

    public CreditTransactionEntity() {}
}
