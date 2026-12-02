package com.gusgraujo.atsoptimizer.infrastructure.security;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("matchAuthz")
@RequiredArgsConstructor
public class MatchAuthorizationService {

    private final UserService userService;
    private final MatchRecordRepositoryPort matchRecordRepository;
    private final CandidateRepositoryPort candidateRepository;
    private final ResumeRepositoryPort resumeRepository;

    public boolean canAccessMatch(String matchId, AuthenticatedUser auth) {
        if (auth == null) return false;
        if (auth.role() == UserRole.ADMIN) return true;

        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());

        return matchRecordRepository.findById(matchId)
                .map(record -> isOwner(record, user))
                .orElse(false);
    }

    public boolean canAccessCandidate(String candidateId, AuthenticatedUser auth) {
        if (auth == null) return false;
        if (auth.role() == UserRole.ADMIN) return true;

        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return candidateRepository.findAllByUserId(user.id())
                .stream().anyMatch(c -> candidateId.equals(c.id()));
    }

    public boolean isAdmin(AuthenticatedUser auth) {
        return auth != null && auth.role() == UserRole.ADMIN;
    }

    private boolean isOwner(MatchRecord record, User user) {
        if (record.resumeId() != null) {
            return resumeRepository.findById(record.resumeId())
                    .map(resume -> resume.userId().equals(user.id()))
                    .orElse(false);
        }
        // Legacy: match criado via candidate (antes de resumeId existir)
        return record.candidateId() != null &&
                candidateRepository.findAllByUserId(user.id())
                        .stream().anyMatch(c -> record.candidateId().equals(c.id()));
    }
}
