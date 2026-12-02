package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

@Service
@RequiredArgsConstructor
public class DuplicateCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;
    private final CvProfilePlanLimitService planLimitService;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String profileId) {
        CvProfile source = ownershipService.requireOwnedActive(profileId, userId);
        CvProfile base = source.base()
            ? source
            : ownershipService.requireOwnedBase(source.baseProfileId(), userId);
        planLimitService.ensureCanCreateVariant(userId);
        CvProfile copy = repository.save(sanitizer.duplicate(source, base));
        rankCache.evictUser(userId);
        return copy;
    }
}
