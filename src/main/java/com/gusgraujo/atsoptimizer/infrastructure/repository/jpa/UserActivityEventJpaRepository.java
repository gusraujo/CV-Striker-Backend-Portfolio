package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserActivityEventEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserActivityEventJpaRepository extends JpaRepository<UserActivityEventEntity, UUID> {

    @Query("""
            select e from UserActivityEventEntity e
            where (:userId is null or e.userId = :userId)
              and (:from is null or e.occurredAt >= :from)
              and (:to is null or e.occurredAt <= :to)
              and (:category is null or e.category = :category)
              and (:eventName is null or e.eventName = :eventName)
              and (:outcome is null or e.outcome = :outcome)
            order by e.occurredAt desc
            """)
    List<UserActivityEventEntity> search(
            @Param("userId") String userId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("category") String category,
            @Param("eventName") String eventName,
            @Param("outcome") String outcome,
            Pageable pageable
    );
}
