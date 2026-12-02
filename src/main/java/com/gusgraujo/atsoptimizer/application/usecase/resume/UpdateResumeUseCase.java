package com.gusgraujo.atsoptimizer.application.usecase.resume;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ResumeToCvProfileDataMapper;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;
    private final CvProfileRepositoryPort cvProfileRepository;
    private final ResumeToCvProfileDataMapper dataMapper;

    @Transactional
    public Resume execute(String resumeId, String userId, Resume resume) {
        Resume existing = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(resumeId));
        if (!existing.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to resume: " + resumeId);
        }
        Resume updated = resumeRepository.update(resumeId, resume);
        syncLinkedCvProfile(resumeId, userId, updated);
        return updated;
    }

    private void syncLinkedCvProfile(String resumeId, String userId, Resume updated) {
        cvProfileRepository.findBySourceResumeId(resumeId).ifPresent(profile -> {
            if (!profile.userId().equals(userId)) return;
            CvProfile synced = new CvProfile(
                profile.id(), profile.userId(), profile.profileType(), profile.baseProfileId(),
                profile.status(), profile.derivationType(), profile.sourceResumeId(), profile.baseVersion(), profile.syncedBaseVersion(),
                profile.name(), profile.targetRole(), profile.area(), profile.seniority(),
                profile.priorityKeywords(), profile.primary(), profile.templateId(), profile.colorId(),
                profile.lang(), dataMapper.map(updated), profile.lastUsedAt(), profile.archivedAt(),
                profile.createdAt(), profile.updatedAt()
            );
            cvProfileRepository.update(synced);
        });
    }
}
