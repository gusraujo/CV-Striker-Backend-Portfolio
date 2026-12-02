package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ResumeToCvProfileDataMapper;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.BaseCvProfileAlreadyExistsException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateBaseFromResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;
    private final CvProfileRepositoryPort cvProfileRepository;
    private final ResumeToCvProfileDataMapper dataMapper;
    private final CreateCvProfileUseCase createCvProfileUseCase;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CvProfile execute(String userId, String resumeId) {
        CvProfile migrated = cvProfileRepository.findBySourceResumeId(resumeId).orElse(null);
        if (migrated != null) {
            if (!migrated.userId().equals(userId)) {
                throw new ForbiddenException("Access denied to resume: " + resumeId);
            }
            return migrated;
        }

        Resume resume = resumeRepository.findById(resumeId).orElseThrow(() -> new ResumeNotFoundException(resumeId));
        if (!resume.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to resume: " + resumeId);
        }
        if (cvProfileRepository.findActiveBaseByUserId(userId).isPresent()) {
            throw new BaseCvProfileAlreadyExistsException();
        }

        CvProfile draft = new CvProfile(
            null, userId, CvProfileType.BASE, null, CvProfileStatus.ACTIVE, resume.id(), 1, 1,
            resume.name(), null, "Outro", "Nao informado", List.of(), true, resume.templateId(), null,
            "PT_BR", dataMapper.map(resume), null, null, null, null
        );
        return createCvProfileUseCase.execute(userId, draft);
    }
}
