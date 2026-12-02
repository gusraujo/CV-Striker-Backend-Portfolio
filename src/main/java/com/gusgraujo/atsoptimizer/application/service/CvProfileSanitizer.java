package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileDerivationType;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CvProfileSanitizer {

    private static final List<String> ALLOWED_LANGUAGES = List.of("PT_BR", "EN", "ES");
    private static final int NAME_MAX_LENGTH = 60;
    private static final int TARGET_ROLE_MAX_LENGTH = 120;
    private static final int AREA_MAX_LENGTH = 50;
    private static final int SENIORITY_MAX_LENGTH = 30;
    private static final int TEMPLATE_ID_MAX_LENGTH = 50;
    private static final int COLOR_ID_MAX_LENGTH = 50;
    private static final int LANG_MAX_LENGTH = 10;

    public CvProfile forCreateBase(String userId, CvProfile draft) {
        return buildNew(
            userId,
            CvProfileType.BASE,
            null,
            draft.status() == CvProfileStatus.DRAFT ? CvProfileStatus.DRAFT : CvProfileStatus.ACTIVE,
            draft.sourceResumeId(),
            1,
            1,
            draft,
            cleanTargetRoleOptional(draft.targetRole())
        );
    }

    public CvProfile forCreateVariant(String userId, CvProfile draft, CvProfile base) {
        return buildNew(
            userId,
            CvProfileType.VARIANT,
            base.id(),
            draft.status() == CvProfileStatus.DRAFT ? CvProfileStatus.DRAFT : CvProfileStatus.ACTIVE,
            null,
            base.baseVersion(),
            base.baseVersion(),
            draft,
            cleanTargetRoleRequired(draft.targetRole())
        );
    }

    public CvProfile derived(CvProfile base, CvProfile focusDraft) {
        CvProfile draftWithBaseData = new CvProfile(
            null,
            base.userId(),
            CvProfileType.VARIANT,
            base.id(),
            focusDraft.status(),
            null,
            base.baseVersion(),
            base.baseVersion(),
            focusDraft.name(),
            focusDraft.targetRole(),
            focusDraft.area(),
            focusDraft.seniority(),
            focusDraft.priorityKeywords(),
            false,
            focusDraft.templateId() != null ? focusDraft.templateId() : base.templateId(),
            focusDraft.colorId() != null ? focusDraft.colorId() : base.colorId(),
            focusDraft.lang() != null ? focusDraft.lang() : base.lang(),
            base.resumeData(),
            null,
            null,
            null,
            null
        );
        return forCreateVariant(base.userId(), draftWithBaseData, base);
    }

    public CvProfile forUpdate(CvProfile existing, CvProfile draft) {
        int baseVersion = existing.base() ? existing.baseVersion() + 1 : existing.baseVersion();
        int syncedBaseVersion = existing.base() ? baseVersion : existing.syncedBaseVersion();
        return new CvProfile(
            existing.id(),
            existing.userId(),
            existing.profileType(),
            existing.baseProfileId(),
            existing.status(),
            existing.derivationType(),
            existing.sourceResumeId(),
            baseVersion,
            syncedBaseVersion,
            cleanName(draft.name()),
            existing.base() ? cleanTargetRoleOptional(draft.targetRole()) : cleanTargetRoleRequired(draft.targetRole()),
            cleanArea(draft.area()),
            cleanSeniority(draft.seniority()),
            cleanKeywords(draft.priorityKeywords()),
            draft.primary(),
            cleanTemplateId(draft.templateId()),
            cleanColorId(draft.colorId()),
            cleanLang(draft.lang()),
            draft.resumeData(),
            existing.lastUsedAt(),
            existing.archivedAt(),
            existing.createdAt(),
            existing.updatedAt()
        );
    }

    public CvProfile duplicate(CvProfile source, CvProfile base) {
        CvProfile focus = new CvProfile(
            null,
            source.userId(),
            truncate("Copia de " + source.name(), NAME_MAX_LENGTH),
            source.targetRole(),
            source.area(),
            source.seniority(),
            source.priorityKeywords(),
            false,
            source.templateId(),
            source.colorId(),
            source.lang(),
            source.resumeData(),
            null,
            null,
            null,
            null
        );
        return forCreateVariant(source.userId(), focus, base);
    }

    public CvProfile withPrimary(CvProfile profile, boolean primary) {
        return copy(profile, profile.profileType(), profile.baseProfileId(), profile.status(), profile.baseVersion(),
            profile.syncedBaseVersion(), primary, profile.resumeData(), profile.archivedAt());
    }

    public CvProfile archived(CvProfile profile, Instant archivedAt) {
        CvProfileStatus status = archivedAt == null ? CvProfileStatus.ACTIVE : CvProfileStatus.ARCHIVED;
        return copy(profile, profile.profileType(), profile.baseProfileId(), status, profile.baseVersion(),
            profile.syncedBaseVersion(), false, profile.resumeData(), archivedAt);
    }

    public CvProfile asBase(CvProfile profile, int baseVersion) {
        return copy(profile, CvProfileType.BASE, null, CvProfileStatus.ACTIVE, baseVersion,
            baseVersion, true, profile.resumeData(), null);
    }

    public CvProfile asVariant(CvProfile profile, CvProfile base) {
        return copy(profile, CvProfileType.VARIANT, base.id(), profile.status(), base.baseVersion(),
            Math.min(profile.syncedBaseVersion(), base.baseVersion()), false, profile.resumeData(),
            profile.archivedAt());
    }

    public CvProfile synced(CvProfile variant, CvProfile base, com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData data) {
        return copy(variant, CvProfileType.VARIANT, base.id(), variant.status(), base.baseVersion(),
            base.baseVersion(), variant.primary(), data, variant.archivedAt());
    }

    public CvProfile translated(CvProfile base, String name, String targetLanguage,
                                com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData translatedData) {
        CvProfile draft = new CvProfile(
            null, base.userId(), CvProfileType.VARIANT, base.id(), CvProfileStatus.ACTIVE,
            CvProfileDerivationType.TRANSLATED, null, base.baseVersion(), base.baseVersion(),
            name, base.targetRole(), base.area(), base.seniority(), base.priorityKeywords(), false,
            base.templateId(), base.colorId(), targetLanguage, translatedData,
            null, null, null, null
        );
        return forCreateVariant(base.userId(), draft, base);
    }

    public CvProfile retranslated(CvProfile variant, CvProfile base,
                                  com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData translatedData) {
        return new CvProfile(
            variant.id(), variant.userId(), variant.profileType(), base.id(), variant.status(),
            CvProfileDerivationType.TRANSLATED, variant.sourceResumeId(), base.baseVersion(), base.baseVersion(),
            variant.name(), variant.targetRole(), variant.area(), variant.seniority(), variant.priorityKeywords(),
            variant.primary(), variant.templateId(), variant.colorId(), variant.lang(), translatedData,
            variant.lastUsedAt(), variant.archivedAt(), variant.createdAt(), variant.updatedAt()
        );
    }

    private CvProfile buildNew(
        String userId,
        CvProfileType type,
        String baseProfileId,
        CvProfileStatus status,
        String sourceResumeId,
        int baseVersion,
        int syncedBaseVersion,
        CvProfile draft,
        String targetRole
    ) {
        return new CvProfile(
            null,
            userId,
            type,
            baseProfileId,
            status,
            draft.derivationType() == null ? CvProfileDerivationType.MANUAL : draft.derivationType(),
            sourceResumeId,
            baseVersion,
            syncedBaseVersion,
            cleanName(draft.name()),
            targetRole,
            cleanArea(draft.area()),
            cleanSeniority(draft.seniority()),
            cleanKeywords(draft.priorityKeywords()),
            draft.primary(),
            cleanTemplateId(draft.templateId()),
            cleanColorId(draft.colorId()),
            cleanLang(draft.lang()),
            draft.resumeData(),
            null,
            null,
            null,
            null
        );
    }

    private CvProfile copy(
        CvProfile profile,
        CvProfileType type,
        String baseProfileId,
        CvProfileStatus status,
        int baseVersion,
        int syncedBaseVersion,
        boolean primary,
        com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData data,
        Instant archivedAt
    ) {
        return new CvProfile(
            profile.id(),
            profile.userId(),
            type,
            baseProfileId,
            status,
            profile.derivationType() == null ? CvProfileDerivationType.MANUAL : profile.derivationType(),
            profile.sourceResumeId(),
            baseVersion,
            syncedBaseVersion,
            cleanName(profile.name()),
            cleanTargetRoleOptional(profile.targetRole()),
            cleanArea(profile.area()),
            cleanSeniority(profile.seniority()),
            cleanKeywords(profile.priorityKeywords()),
            primary,
            cleanTemplateId(profile.templateId()),
            cleanColorId(profile.colorId()),
            cleanLang(profile.lang()),
            data,
            profile.lastUsedAt(),
            archivedAt,
            profile.createdAt(),
            profile.updatedAt()
        );
    }

    private String cleanRequired(String value, String field) {
        String cleaned = cleanOptional(value);
        if (cleaned == null) {
            throw new IllegalArgumentException(field + " is required");
        }
        return cleaned;
    }

    private String cleanLang(String lang) {
        String cleaned = truncate(cleanRequired(lang, "lang").toUpperCase().replace('-', '_'), LANG_MAX_LENGTH);
        if (!ALLOWED_LANGUAGES.contains(cleaned)) {
            throw new IllegalArgumentException("lang must be one of PT_BR, EN or ES");
        }
        return cleaned;
    }

    private String cleanOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String cleanName(String value) {
        return truncate(cleanRequired(value, "name"), NAME_MAX_LENGTH);
    }

    private String cleanTargetRoleRequired(String value) {
        return truncate(cleanRequired(value, "targetRole"), TARGET_ROLE_MAX_LENGTH);
    }

    private String cleanTargetRoleOptional(String value) {
        return truncate(cleanOptional(value), TARGET_ROLE_MAX_LENGTH);
    }

    private String cleanArea(String value) {
        return truncate(cleanRequired(value, "area"), AREA_MAX_LENGTH);
    }

    private String cleanSeniority(String value) {
        return truncate(cleanRequired(value, "seniority"), SENIORITY_MAX_LENGTH);
    }

    private String cleanTemplateId(String value) {
        return truncate(cleanOptional(value), TEMPLATE_ID_MAX_LENGTH);
    }

    private String cleanColorId(String value) {
        return truncate(cleanOptional(value), COLOR_ID_MAX_LENGTH);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private List<String> cleanKeywords(List<String> keywords) {
        if (keywords == null) {
            return List.of();
        }
        return keywords.stream()
            .filter(value -> value != null && !value.isBlank())
            .map(String::trim)
            .distinct()
            .limit(40)
            .toList();
    }
}
