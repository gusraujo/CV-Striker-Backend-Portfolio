package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkResumeToProfileUseCase {

    private final CvProfileRepositoryPort cvProfileRepository;
    private final ResumeRepositoryPort resumeRepository;

    @Transactional
    public String execute(String userId, String cvProfileId) {
        CvProfile profile = cvProfileRepository.findById(cvProfileId)
            .orElseThrow(() -> new CvProfileNotFoundException(cvProfileId));
        if (!profile.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to cv-profile: " + cvProfileId);
        }
        if (profile.sourceResumeId() != null) {
            return profile.sourceResumeId();
        }
        if (profile.resumeData() == null) {
            throw new CvProfileBusinessException(
                "NO_RESUME_DATA",
                "Este perfil não tem dados de currículo para criar um editor vinculado."
            );
        }

        Resume saved = resumeRepository.save(buildResume(profile));

        CvProfile linked = new CvProfile(
            profile.id(), profile.userId(), profile.profileType(), profile.baseProfileId(),
            profile.status(), profile.derivationType(), saved.id(), profile.baseVersion(), profile.syncedBaseVersion(),
            profile.name(), profile.targetRole(), profile.area(), profile.seniority(),
            profile.priorityKeywords(), profile.primary(), profile.templateId(), profile.colorId(),
            profile.lang(), profile.resumeData(), profile.lastUsedAt(), profile.archivedAt(),
            profile.createdAt(), profile.updatedAt()
        );
        cvProfileRepository.update(linked);

        return saved.id();
    }

    private Resume buildResume(CvProfile profile) {
        ResumeVariantData data = profile.resumeData();
        return new Resume(
            null, profile.userId(), profile.name(), profile.templateId(),
            data.summary(),
            data.skills(),
            safe(data.experiences()),
            safe(data.education()),
            safe(data.certifications()),
            safe(data.languages()),
            safe(data.projects()),
            null, null, null
        );
    }

    private <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }
}
