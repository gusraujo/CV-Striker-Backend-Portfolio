package com.gusgraujo.atsoptimizer.application.usecase.userprofile;

import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpsertMyProfileUseCase {

    private final UserProfileRepositoryPort userProfileRepository;

    @Transactional
    public UserProfile execute(String userId, UserProfile profile) {
        boolean exists = userProfileRepository.findByUserId(userId).isPresent();
        if (exists) {
            return userProfileRepository.update(userId, profile);
        }
        UserProfile withOwner = new UserProfile(
                null,
                userId,
                profile.name(),
                profile.email(),
                profile.phone(),
                profile.city(),
                profile.state(),
                profile.linkedin(),
                profile.github(),
                profile.portfolio(),
                null,
                null
        );
        return userProfileRepository.save(withOwner);
    }
}
