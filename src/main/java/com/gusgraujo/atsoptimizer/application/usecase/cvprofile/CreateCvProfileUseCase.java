package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.BaseCvProfileAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

@Service
@RequiredArgsConstructor
public class CreateCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;
    private final CvProfilePlanLimitService planLimitService;
    private final com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService ownershipService;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, CvProfile draft) {
        CvProfileType type = resolveType(userId, draft);
        CvProfile profile;
        if (type == CvProfileType.BASE) {
            if (repository.findActiveBaseByUserId(userId).isPresent()) {
                throw new BaseCvProfileAlreadyExistsException();
            }
            profile = sanitizer.forCreateBase(userId, draft);
        } else {
            planLimitService.ensureCanCreateVariant(userId);
            if (draft.baseProfileId() == null || draft.baseProfileId().isBlank()) {
                throw new IllegalArgumentException("baseProfileId is required for a variation");
            }
            CvProfile base = ownershipService.requireOwnedBase(draft.baseProfileId(), userId);
            profile = sanitizer.forCreateVariant(userId, draft, base);
        }
        if (profile.primary()) {
            repository.clearPrimaryForUser(userId);
        }
        CvProfile saved = repository.save(profile);
        rankCache.evictUser(userId);
        return saved;
    }

    private CvProfileType resolveType(String userId, CvProfile draft) {
        if (draft.profileType() != null) {
            return draft.profileType();
        }
        return repository.findActiveBaseByUserId(userId).isEmpty() ? CvProfileType.BASE : CvProfileType.VARIANT;
    }
}
