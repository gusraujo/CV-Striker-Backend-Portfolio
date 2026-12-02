package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.StripeWebhookEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StripeWebhookEventJpaRepository extends JpaRepository<StripeWebhookEventEntity, String> {
}
