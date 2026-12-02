package com.gusgraujo.atsoptimizer.application.usecase.resume;

import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListResumesUseCase {

    private final ResumeRepositoryPort resumeRepository;

    public List<Resume> execute(String userId) {
        return resumeRepository.findAllByUserId(userId);
    }
}
