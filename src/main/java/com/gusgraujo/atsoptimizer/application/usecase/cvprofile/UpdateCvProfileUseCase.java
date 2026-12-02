package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional
    public CvProfile execute(String userId, String profileId, CvProfile draft) {
        CvProfile existing = ownershipService.requireOwnedActive(profileId, userId);
        CvProfile updated = sanitizer.forUpdate(existing, draft);
        if (updated.primary()) {
            repository.clearPrimaryForUser(userId);
        }
        CvProfile saved = repository.update(updated);
        rankCache.evictUser(userId);
        return saved;
    }
}
