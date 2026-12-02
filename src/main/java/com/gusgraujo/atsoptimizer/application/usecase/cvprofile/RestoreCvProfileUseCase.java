package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.BaseCvProfileAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

@Service
@RequiredArgsConstructor
public class RestoreCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;
    private final CvProfilePlanLimitService planLimitService;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String profileId) {
        CvProfile profile = ownershipService.requireOwned(profileId, userId);
        if (!profile.archived()) {
            return profile;
        }
        if (profile.base() && repository.findActiveBaseByUserId(userId).isPresent()) {
            throw new BaseCvProfileAlreadyExistsException();
        }
        if (profile.variant()) {
            planLimitService.ensureCanCreateVariant(userId);
        }
        CvProfile restored = repository.update(sanitizer.archived(profile, null));
        rankCache.evictUser(userId);
        return restored;
    }
}
