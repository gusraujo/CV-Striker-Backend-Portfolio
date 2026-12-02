package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeriveCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfilePlanLimitService planLimitService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String baseProfileId, CvProfile focusDraft) {
        CvProfile base = ownershipService.requireOwnedBase(baseProfileId, userId);
        planLimitService.ensureCanCreateVariant(userId);
        CvProfile saved = repository.save(sanitizer.derived(base, focusDraft));
        rankCache.evictUser(userId);
        return saved;
    }
}
