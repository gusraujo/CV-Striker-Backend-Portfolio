package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.ResumeTextAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CreateSnapshotFromResumeUseCase {

    private final ResumeRepositoryPort resumeRepository;
    private final LinkedInProfileSnapshotRepositoryPort snapshotRepository;
    private final ResumeTextAssembler resumeTextAssembler;

    @Transactional
    public LinkedInProfileSnapshot execute(String userId, String resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(resumeId));

        if (!resume.userId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Resume does not belong to this user");
        }

        String profileText = resumeTextAssembler.toLinkedInProfileText(resume);

        LinkedInProfileSnapshot snapshot = new LinkedInProfileSnapshot(
                null, userId, null, profileText, SnapshotSource.RESUME, null, null
        );

        return snapshotRepository.save(snapshot);
    }
}
