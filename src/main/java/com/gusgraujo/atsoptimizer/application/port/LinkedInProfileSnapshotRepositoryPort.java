package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;

import java.util.Optional;

public interface LinkedInProfileSnapshotRepositoryPort {

    LinkedInProfileSnapshot save(LinkedInProfileSnapshot snapshot);

    Optional<LinkedInProfileSnapshot> findLatestByUserId(String userId);

    Optional<LinkedInProfileSnapshot> findById(String id);
}
