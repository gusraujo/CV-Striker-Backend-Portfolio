package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetCvProfileHistoryUseCase {

    private final CvProfileOwnershipService ownershipService;
    private final MatchRecordRepositoryPort matchRecordRepository;

    public List<MatchRecord> execute(String userId, String profileId, int page, int size) {
        ownershipService.requireOwned(profileId, userId);
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        return matchRecordRepository.findByCvProfileId(profileId, safePage, safeSize);
    }
}
