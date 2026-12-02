package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInAnalysisNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class GetLinkedInAnalysisUseCase {

    private final LinkedInAnalysisRepositoryPort analysisRepository;

    @Transactional(readOnly = true)
    public LinkedInAnalysis execute(String userId, String analysisId) {
        LinkedInAnalysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new LinkedInAnalysisNotFoundException(analysisId));

        if (!analysis.userId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Analysis does not belong to this user");
        }

        return analysis;
    }

    @Transactional(readOnly = true)
    public LinkedInAnalysis executeLatest(String userId) {
        return analysisRepository.findLatestByUserId(userId)
                .orElseThrow(() -> new LinkedInAnalysisNotFoundException("latest for user " + userId));
    }
}
