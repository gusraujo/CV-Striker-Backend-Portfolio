package com.gusgraujo.atsoptimizer.application.usecase.userprofile;

import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetMyProfileUseCase {

    private final UserProfileRepositoryPort userProfileRepository;

    public Optional<UserProfile> execute(String userId) {
        return userProfileRepository.findByUserId(userId);
    }
}
