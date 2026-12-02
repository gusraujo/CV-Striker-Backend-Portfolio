package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.service.ResumeVariantMarkdownSanitizer;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RetranslateCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final PlanEntitlementService entitlementService;
    private final CvProfileTranslationPort translationPort;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional
    public CvProfile execute(String userId, String profileId) {
        entitlementService.requirePro(userId, "Retraduzir curriculos");
        CvProfile variant = ownershipService.requireOwnedActive(profileId, userId);
        if (!variant.translated() || variant.baseProfileId() == null) {
            throw new CvProfileBusinessException(
                "PROFILE_NOT_TRANSLATED",
                "Somente variacoes traduzidas podem ser retraduzidas."
            );
        }

        CvProfile base = ownershipService.requireOwnedBase(variant.baseProfileId(), userId);
        if (base.resumeData() == null) {
            throw new CvProfileBusinessException("BASE_RESUME_DATA_MISSING", "O Curriculo Base nao possui conteudo para traduzir.");
        }

        ResumeVariantData translated = ResumeVariantMarkdownSanitizer.sanitize(
            translationPort.translateProfile(base.resumeData(), variant.lang())
        );
        CvProfile saved = repository.update(sanitizer.retranslated(variant, base, translated));
        rankCache.evictUser(userId);
        return saved;
    }
}
