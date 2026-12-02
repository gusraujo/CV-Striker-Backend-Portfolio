package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.service.ResumeVariantMarkdownSanitizer;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.TranslationVariantLimitReachedException;
import com.gusgraujo.atsoptimizer.domain.exception.VariantLimitReachedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TranslateCvProfileUseCase {

    private final CvProfileRepositoryPort repository;
    private final CvProfileOwnershipService ownershipService;
    private final CvProfilePlanLimitService planLimitService;
    private final PlanEntitlementService entitlementService;
    private final CvProfileTranslationPort translationPort;
    private final CvProfileSanitizer sanitizer;
    private final CvProfileRankCache rankCache;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String baseProfileId, String name, String targetLanguage) {
        entitlementService.requirePro(userId, "Traduzir curriculos");
        CvProfile base = ownershipService.requireOwnedBase(baseProfileId, userId);
        String target = validateTargetLanguage(base.lang(), targetLanguage);
        ensureVariantCapacity(userId);
        if (base.resumeData() == null) {
            throw new CvProfileBusinessException("BASE_RESUME_DATA_MISSING", "O Curriculo Base nao possui conteudo para traduzir.");
        }

        ResumeVariantData translated = ResumeVariantMarkdownSanitizer.sanitize(
            translationPort.translateProfile(base.resumeData(), target)
        );
        CvProfile saved = repository.save(sanitizer.translated(base, name, target, translated));
        rankCache.evictUser(userId);
        return saved;
    }

    private String validateTargetLanguage(String baseLanguage, String targetLanguage) {
        String target = targetLanguage == null ? "" : targetLanguage.trim().toUpperCase(Locale.ROOT);
        if (!target.equals("EN") && !target.equals("ES")) {
            throw new CvProfileBusinessException("INVALID_TARGET_LANGUAGE", "O idioma de destino deve ser EN ou ES.");
        }
        if (target.equalsIgnoreCase(baseLanguage)) {
            throw new CvProfileBusinessException("SAME_TARGET_LANGUAGE", "O idioma de destino deve ser diferente do Curriculo Base.");
        }
        return target;
    }

    private void ensureVariantCapacity(String userId) {
        try {
            planLimitService.ensureCanCreateVariant(userId);
        } catch (VariantLimitReachedException ex) {
            throw new TranslationVariantLimitReachedException();
        }
    }
}
