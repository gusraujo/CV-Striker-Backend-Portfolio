package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CvProfileOwnershipService {

    private final CvProfileRepositoryPort repository;

    public CvProfile requireOwned(String profileId, String userId) {
        CvProfile profile = repository.findById(profileId)
            .orElseThrow(() -> new CvProfileNotFoundException(profileId));

        if (!profile.userId().equals(userId)) {
            throw new ForbiddenException("Access denied to CV profile: " + profileId);
        }

        return profile;
    }

    public CvProfile requireOwnedActive(String profileId, String userId) {
        CvProfile profile = requireOwned(profileId, userId);
        if (profile.archived()) {
            throw new IllegalArgumentException("CV profile is archived: " + profileId);
        }
        return profile;
    }

    public CvProfile requireOwnedBase(String profileId, String userId) {
        CvProfile profile = requireOwnedActive(profileId, userId);
        if (!profile.base()) {
            throw new CvProfileBusinessException(
                "cannot_derive_from_variant",
                "Variações só podem ser criadas a partir do Currículo Base."
            );
        }
        return profile;
    }

    public void markUsed(String profileId) {
        repository.touchLastUsedAt(profileId, Instant.now());
    }
}
