package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.StripeWebhookEventJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.StripeWebhookEventEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class StripeWebhookEventTracker {

    private static final String PROCESSING = "PROCESSING";
    private static final String PROCESSED = "PROCESSED";
    private static final String FAILED = "FAILED";

    private final StripeWebhookEventJpaRepository repository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean begin(String eventId, String eventType) {
        StripeWebhookEventEntity event = repository.findById(eventId).orElse(null);
        if (event != null && PROCESSED.equals(event.getStatus())) {
            return false;
        }
        if (event != null && PROCESSING.equals(event.getStatus())
                && event.getUpdatedAt() != null
                && event.getUpdatedAt().isAfter(Instant.now().minus(5, ChronoUnit.MINUTES))) {
            return false;
        }
        if (event == null) {
            event = new StripeWebhookEventEntity();
            event.setEventId(eventId);
            event.setAttempts(0);
        }
        event.setEventType(eventType);
        event.setStatus(PROCESSING);
        event.setAttempts(event.getAttempts() + 1);
        event.setErrorMessage(null);
        repository.saveAndFlush(event);
        return true;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(String eventId) {
        repository.findById(eventId).ifPresent(event -> {
            event.setStatus(PROCESSED);
            event.setProcessedAt(Instant.now());
            event.setErrorMessage(null);
            repository.save(event);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(String eventId, Throwable error) {
        repository.findById(eventId).ifPresent(event -> {
            event.setStatus(FAILED);
            event.setErrorMessage(truncate(error.getMessage()));
            repository.save(event);
        });
    }

    private String truncate(String message) {
        if (message == null) {
            return "Unknown webhook processing error";
        }
        return message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
