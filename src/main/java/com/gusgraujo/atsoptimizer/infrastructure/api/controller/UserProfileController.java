package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.userprofile.GetMyProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.userprofile.UpsertMyProfileUseCase;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.userprofile.UserProfileRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.userprofile.UserProfileResponse;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;
    private final GetMyProfileUseCase getMyProfileUseCase;
    private final UpsertMyProfileUseCase upsertMyProfileUseCase;

    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserProfileResponse> getMe(@AuthenticationPrincipal AuthenticatedUser auth) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return getMyProfileUseCase.execute(user.id())
                .map(p -> ResponseEntity.ok(toResponse(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(
            value = "/me",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<UserProfileResponse> upsertMe(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody @Valid UserProfileRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        UserProfile profile = toDomain(request);
        UserProfile saved = upsertMyProfileUseCase.execute(user.id(), profile);
        return ResponseEntity.ok(toResponse(saved));
    }

    private UserProfile toDomain(UserProfileRequest request) {
        return new UserProfile(
                null,
                null,
                request.name(),
                request.email(),
                request.phone(),
                request.city(),
                request.state(),
                request.linkedin(),
                request.github(),
                request.portfolio(),
                null,
                null
        );
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.id(),
                profile.userId(),
                profile.name(),
                profile.email(),
                profile.phone(),
                profile.city(),
                profile.state(),
                profile.linkedin(),
                profile.github(),
                profile.portfolio(),
                profile.createdAt(),
                profile.updatedAt()
        );
    }
}
