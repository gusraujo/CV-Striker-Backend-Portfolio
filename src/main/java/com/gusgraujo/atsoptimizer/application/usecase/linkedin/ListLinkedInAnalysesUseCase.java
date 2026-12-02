package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListLinkedInAnalysesUseCase {

    private final LinkedInAnalysisRepositoryPort analysisRepository;

    @Transactional(readOnly = true)
    public List<LinkedInAnalysis> execute(String userId) {
        return analysisRepository.findAllByUserId(userId);
    }
}
