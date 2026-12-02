package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SetAsBaseCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String profileId) {
        CvProfile target = ownershipService.requireOwnedActive(profileId, userId);
        if (target.base()) {
            return target;
        }

        CvProfile oldBase = repository.findActiveBaseByUserId(userId).orElse(null);
        int newVersion = oldBase == null ? target.baseVersion() + 1 : oldBase.baseVersion() + 1;
        CvProfile newBase = sanitizer.asBase(target, newVersion);

        if (oldBase != null) {
            repository.update(sanitizer.asVariant(oldBase, newBase));
            repository.flush();
        }

        List<CvProfile> profiles = repository.findAllByUserId(userId, true);
        for (CvProfile profile : profiles) {
            if (!profile.id().equals(target.id()) && profile.variant()) {
                repository.update(sanitizer.asVariant(profile, newBase));
            }
        }

        CvProfile saved = repository.update(newBase);
        rankCache.evictUser(userId);
        return saved;
    }
}
