package com.gusgraujo.atsoptimizer.domain.cvprofile;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import java.time.Instant;
import java.util.List;

public record CvProfile(
    String id,
    String userId,
    CvProfileType profileType,
    String baseProfileId,
    CvProfileStatus status,
    CvProfileDerivationType derivationType,
    String sourceResumeId,
    int baseVersion,
    int syncedBaseVersion,
    String name,
    String targetRole,
    String area,
    String seniority,
    List<String> priorityKeywords,
    boolean primary,
    String templateId,
    String colorId,
    String lang,
    ResumeVariantData resumeData,
    Instant lastUsedAt,
    Instant archivedAt,
    Instant createdAt,
    Instant updatedAt
) {
    public CvProfile(
        String id,
        String userId,
        CvProfileType profileType,
        String baseProfileId,
        CvProfileStatus status,
        String sourceResumeId,
        int baseVersion,
        int syncedBaseVersion,
        String name,
        String targetRole,
        String area,
        String seniority,
        List<String> priorityKeywords,
        boolean primary,
        String templateId,
        String colorId,
        String lang,
        ResumeVariantData resumeData,
        Instant lastUsedAt,
        Instant archivedAt,
        Instant createdAt,
        Instant updatedAt
    ) {
        this(id, userId, profileType, baseProfileId, status, CvProfileDerivationType.MANUAL,
            sourceResumeId, baseVersion, syncedBaseVersion, name, targetRole, area, seniority,
            priorityKeywords, primary, templateId, colorId, lang, resumeData, lastUsedAt,
            archivedAt, createdAt, updatedAt);
    }

    public CvProfile(
        String id,
        String userId,
        String name,
        String targetRole,
        String area,
        String seniority,
        List<String> priorityKeywords,
        boolean primary,
        String templateId,
        String colorId,
        String lang,
        ResumeVariantData resumeData,
        Instant lastUsedAt,
        Instant archivedAt,
        Instant createdAt,
        Instant updatedAt
    ) {
        this(
            id,
            userId,
            null,
            null,
            archivedAt == null ? CvProfileStatus.ACTIVE : CvProfileStatus.ARCHIVED,
            CvProfileDerivationType.MANUAL,
            null,
            1,
            1,
            name,
            targetRole,
            area,
            seniority,
            priorityKeywords,
            primary,
            templateId,
            colorId,
            lang,
            resumeData,
            lastUsedAt,
            archivedAt,
            createdAt,
            updatedAt
        );
    }

    public boolean archived() {
        return archivedAt != null || status == CvProfileStatus.ARCHIVED;
    }

    public boolean base() {
        return profileType == CvProfileType.BASE;
    }

    public boolean variant() {
        return profileType == CvProfileType.VARIANT;
    }

    public boolean translated() {
        return derivationType == CvProfileDerivationType.TRANSLATED;
    }
}
