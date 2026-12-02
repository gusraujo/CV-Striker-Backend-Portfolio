package com.gusgraujo.atsoptimizer.application.usecase.resume;

import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;

    public Resume execute(String resumeId, String userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(resumeId));
        if (!resume.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to resume: " + resumeId);
        }
        return resume;
    }
}
