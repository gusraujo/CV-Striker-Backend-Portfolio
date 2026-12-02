package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LinkedInProfileSnapshotEntity;
import org.springframework.stereotype.Component;

@Component
public class LinkedInSnapshotMapper {

    public LinkedInProfileSnapshotEntity toEntity(LinkedInProfileSnapshot domain) {
        LinkedInProfileSnapshotEntity e = new LinkedInProfileSnapshotEntity();
        e.setUserId(domain.userId());
        e.setProfileUrl(domain.profileUrl());
        e.setRawText(domain.rawText());
        e.setSource(domain.source());
        return e;
    }

    public LinkedInProfileSnapshot toDomain(LinkedInProfileSnapshotEntity e) {
        return new LinkedInProfileSnapshot(
                e.getId(),
                e.getUserId(),
                e.getProfileUrl(),
                e.getRawText(),
                e.getSource(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
