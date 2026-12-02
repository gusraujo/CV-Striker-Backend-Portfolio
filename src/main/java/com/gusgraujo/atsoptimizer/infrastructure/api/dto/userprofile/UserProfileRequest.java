package com.gusgraujo.atsoptimizer.infrastructure.api.dto.userprofile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @Email
        @Size(max = 255)
        String email,

        @Size(max = 255)
        String phone,

        @Size(max = 255)
        String city,

        @Size(max = 255)
        String state,

        @Size(max = 255)
        String linkedin,

        @Size(max = 255)
        String github,

        @Size(max = 255)
        String portfolio
) {}
