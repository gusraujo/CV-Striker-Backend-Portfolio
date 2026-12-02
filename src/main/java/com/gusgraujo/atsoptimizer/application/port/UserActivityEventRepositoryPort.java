package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.activity.UserActivityEvent;

import java.time.Instant;
import java.util.List;

public interface UserActivityEventRepositoryPort {

    UserActivityEvent save(UserActivityEvent event);

    List<UserActivityEvent> findByUserId(
            String userId,
            Instant from,
            Instant to,
            String category,
            String eventName,
            String outcome,
            int limit
    );

    List<UserActivityEvent> findAll(
            Instant from,
            Instant to,
            String category,
            String eventName,
            String outcome,
            int limit
    );
}
