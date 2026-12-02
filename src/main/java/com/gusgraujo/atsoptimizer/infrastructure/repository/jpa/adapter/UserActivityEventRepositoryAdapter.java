package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.UserActivityEventRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.activity.UserActivityEvent;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.UserActivityEventJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.UserActivityEventEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UserActivityEventRepositoryAdapter implements UserActivityEventRepositoryPort {

    private static final int MAX_LIMIT = 10_000;

    private final UserActivityEventJpaRepository jpaRepository;
    private final UserActivityEventEntityMapper mapper;

    @Override
    public UserActivityEvent save(UserActivityEvent event) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(event)));
    }

    @Override
    public List<UserActivityEvent> findByUserId(
            String userId,
            Instant from,
            Instant to,
            String category,
            String eventName,
            String outcome,
            int limit
    ) {
        return search(userId, from, to, category, eventName, outcome, limit);
    }

    @Override
    public List<UserActivityEvent> findAll(
            Instant from,
            Instant to,
            String category,
            String eventName,
            String outcome,
            int limit
    ) {
        return search(null, from, to, category, eventName, outcome, limit);
    }

    private List<UserActivityEvent> search(
            String userId,
            Instant from,
            Instant to,
            String category,
            String eventName,
            String outcome,
            int limit
    ) {
        int sanitizedLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return jpaRepository.search(
                        userId,
                        from,
                        to,
                        category,
                        eventName,
                        outcome,
                        PageRequest.of(0, sanitizedLimit)
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
