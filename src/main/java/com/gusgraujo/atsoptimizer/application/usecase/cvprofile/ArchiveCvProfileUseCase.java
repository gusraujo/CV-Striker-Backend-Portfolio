package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArchiveCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional
    public CvProfile execute(String userId, String profileId) {
        CvProfile profile = ownershipService.requireOwnedActive(profileId, userId);
        if (profile.base()) {
            throw new CvProfileBusinessException(
                "cannot_archive_base",
                "O Currículo Base não pode ser arquivado enquanto for a fonte da verdade."
            );
        }
        CvProfile archived = repository.update(sanitizer.archived(profile, Instant.now()));
        rankCache.evictUser(userId);
        return archived;
    }
}
