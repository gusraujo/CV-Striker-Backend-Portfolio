package com.gusgraujo.atsoptimizer.application.usecase.resume;

import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;

    @Transactional
    public void execute(String resumeId, String userId) {
        Resume existing = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(resumeId));
        if (!existing.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to resume: " + resumeId);
        }
        resumeRepository.deleteById(resumeId);
    }
}
