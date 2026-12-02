package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaveLinkedInSnapshotUseCase {

    private final LinkedInProfileSnapshotRepositoryPort snapshotRepository;

    @Transactional
    public LinkedInProfileSnapshot execute(String userId, String rawText, String profileUrl, SnapshotSource source) {
        LinkedInProfileSnapshot snapshot = new LinkedInProfileSnapshot(
                null, userId, profileUrl, rawText, source, null, null
        );
        return snapshotRepository.save(snapshot);
    }
}
