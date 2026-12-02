package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetLinkedInSnapshotUseCase {

    private final LinkedInProfileSnapshotRepositoryPort snapshotRepository;

    @Transactional(readOnly = true)
    public LinkedInProfileSnapshot execute(String userId) {
        return snapshotRepository.findLatestByUserId(userId)
                .orElseThrow(() -> new LinkedInProfileNotFoundException(userId));
    }
}
