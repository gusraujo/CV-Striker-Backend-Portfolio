package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSyncService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SyncCvProfileWithBaseUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfileSyncService syncService;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional
    public Result execute(String userId, String profileId, List<String> fields, boolean dryRun) {
        CvProfile variant = ownershipService.requireOwnedActive(profileId, userId);
        if (!variant.variant()) {
            throw new CvProfileBusinessException("base_cannot_sync_from_itself", "O Currículo Base não pode sincronizar com ele mesmo.");
        }
        CvProfile base = ownershipService.requireOwnedBase(variant.baseProfileId(), userId);
        ResumeVariantData after = syncService.merge(variant.resumeData(), base.resumeData(), fields);
        if (dryRun) {
            return new Result(variant.resumeData(), after, variant, true);
        }

        CvProfile saved = repository.update(sanitizer.synced(variant, base, after));
        rankCache.evictUser(userId);
        return new Result(variant.resumeData(), after, saved, false);
    }

    public record Result(
        ResumeVariantData before,
        ResumeVariantData after,
        CvProfile profile,
        boolean dryRun
    ) {}
}
