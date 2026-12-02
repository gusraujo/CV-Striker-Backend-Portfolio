package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CvProfileEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CvProfileEntityMapper {

    public CvProfile toDomain(CvProfileEntity entity) {
        if (entity == null) {
            return null;
        }

        return new CvProfile(
            entity.getId(),
            entity.getUserId(),
            entity.getProfileType(),
            entity.getBaseProfileId(),
            entity.getStatus(),
            entity.getDerivationType(),
            entity.getSourceResumeId(),
            entity.getBaseVersion(),
            entity.getSyncedBaseVersion(),
            entity.getName(),
            entity.getTargetRole(),
            entity.getArea(),
            entity.getSeniority(),
            safeList(entity.getPriorityKeywords()),
            entity.isPrimaryProfile(),
            entity.getTemplateId(),
            entity.getColorId(),
            entity.getLang(),
            entity.getResumeData(),
            entity.getLastUsedAt(),
            entity.getArchivedAt(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public CvProfileEntity toEntity(CvProfile profile) {
        CvProfileEntity entity = new CvProfileEntity();
        apply(profile, entity);
        return entity;
    }

    public void apply(CvProfile profile, CvProfileEntity entity) {
        entity.setId(profile.id());
        entity.setUserId(profile.userId());
        entity.setProfileType(profile.profileType());
        entity.setBaseProfileId(profile.baseProfileId());
        entity.setStatus(profile.status());
        entity.setDerivationType(profile.derivationType());
        entity.setSourceResumeId(profile.sourceResumeId());
        entity.setBaseVersion(profile.baseVersion());
        entity.setSyncedBaseVersion(profile.syncedBaseVersion());
        entity.setName(profile.name());
        entity.setTargetRole(profile.targetRole());
        entity.setArea(profile.area());
        entity.setSeniority(profile.seniority());
        entity.setPriorityKeywords(safeList(profile.priorityKeywords()));
        entity.setPrimaryProfile(profile.primary());
        entity.setTemplateId(profile.templateId());
        entity.setColorId(profile.colorId());
        entity.setLang(profile.lang());
        entity.setResumeData(profile.resumeData());
        entity.setLastUsedAt(profile.lastUsedAt());
        entity.setArchivedAt(profile.archivedAt());
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : values;
    }
}
