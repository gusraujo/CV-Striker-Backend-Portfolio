package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;

import java.util.Optional;

public interface UserProfileRepositoryPort {

    Optional<UserProfile> findByUserId(String userId);

    UserProfile save(UserProfile profile);

    UserProfile update(String userId, UserProfile profile);
}
