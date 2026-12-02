package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CvProfileRepositoryPort {
    List<CvProfile> findAllByUserId(String userId, boolean includeArchived);

    List<CvProfile> findTop10ActiveByUserId(String userId);

    List<CvProfile> findTop10ByUserId(String userId);

    long countActiveByUserId(String userId);

    long countActiveByUserIdAndType(String userId, CvProfileType type);

    Optional<CvProfile> findActiveBaseByUserId(String userId);

    Optional<CvProfile> findBySourceResumeId(String sourceResumeId);

    Optional<CvProfile> findById(String id);

    CvProfile save(CvProfile profile);

    CvProfile update(CvProfile profile);

    void flush();

    void clearPrimaryForUser(String userId);

    void touchLastUsedAt(String id, Instant lastUsedAt);
}
