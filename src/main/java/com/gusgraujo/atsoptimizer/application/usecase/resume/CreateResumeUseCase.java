package com.gusgraujo.atsoptimizer.application.usecase.resume;

import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;

    @Transactional
    public Resume execute(String userId, Resume resume) {
        Resume withOwner = new Resume(
                null,
                userId,
                resume.name(),
                resume.templateId(),
                resume.summary(),
                resume.skills(),
                resume.experiences(),
                resume.education(),
                resume.certifications(),
                resume.languages(),
                resume.projects(),
                resume.skillGroups(),
                null,
                null,
                null
        );
        return resumeRepository.save(withOwner);
    }
}
