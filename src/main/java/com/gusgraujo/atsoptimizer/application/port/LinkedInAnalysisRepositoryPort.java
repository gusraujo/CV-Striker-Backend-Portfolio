package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;

import java.util.List;
import java.util.Optional;

public interface LinkedInAnalysisRepositoryPort {

    LinkedInAnalysis save(LinkedInAnalysis analysis);

    Optional<LinkedInAnalysis> findById(String id);

    Optional<LinkedInAnalysis> findLatestByUserId(String userId);

    List<LinkedInAnalysis> findAllByUserId(String userId);
}
