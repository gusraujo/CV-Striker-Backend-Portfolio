package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CvProfileRankResult;
import com.gusgraujo.atsoptimizer.application.service.CvProfileFreshnessService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileHistoryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRankItemResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CvProfileApiMapper {

    private final CvProfileFreshnessService freshnessService;

    public CvProfile toDomain(CvProfileRequest request) {
        return new CvProfile(
            null,
            null,
            request.profileType(),
            request.baseProfileId(),
            request.status() == null ? CvProfileStatus.ACTIVE : request.status(),
            request.sourceResumeId(),
            1,
            1,
            request.name(),
            request.targetRole(),
            request.area(),
            request.seniority(),
            request.priorityKeywords() == null ? List.of() : request.priorityKeywords(),
            Boolean.TRUE.equals(request.isPrimary()),
            request.templateId(),
            request.colorId(),
            request.lang(),
            request.resumeData(),
            null,
            null,
            null,
            null
        );
    }

    public CvProfileResponse toResponse(CvProfile profile) {
        return toResponse(profile, profile.base() ? profile : null);
    }

    public CvProfileResponse toResponse(CvProfile profile, CvProfile base) {
        return new CvProfileResponse(
            profile.id(),
            profile.profileType(),
            profile.baseProfileId(),
            profile.status(),
            profile.derivationType(),
            profile.sourceResumeId(),
            profile.baseVersion(),
            profile.syncedBaseVersion(),
            freshnessService.isOutdated(profile, base),
            freshnessService.outdatedFields(profile, base),
            profile.name(),
            profile.targetRole(),
            profile.area(),
            profile.seniority(),
            profile.priorityKeywords(),
            profile.primary(),
            profile.templateId(),
            profile.colorId(),
            profile.lang(),
            profile.resumeData(),
            profile.lastUsedAt(),
            profile.archivedAt(),
            profile.createdAt(),
            profile.updatedAt()
        );
    }

    public CvProfileRankItemResponse toRankResponse(CvProfileRankResult result) {
        return new CvProfileRankItemResponse(
            result.cvProfileId(),
            result.name(),
            result.targetRole(),
            result.score(),
            result.matchedKeywords(),
            result.missingKeywords(),
            result.boostApplied(),
            result.explanation(),
            result.archived(),
            result.isOutdated()
        );
    }

    public CvProfileHistoryResponse toHistoryResponse(MatchRecord record) {
        int score = record.result() != null ? record.result().overallScore() : 0;
        return new CvProfileHistoryResponse(
            record.id(),
            record.jobTitle(),
            score,
            record.createdAt(),
            record.cvProfileId()
        );
    }
}
