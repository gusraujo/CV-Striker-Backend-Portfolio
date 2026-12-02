package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetMatchRecordUseCase {

    private final MatchRecordRepositoryPort matchRecordRepository;

    public MatchRecord execute(String matchId) {
        return matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));
    }
}