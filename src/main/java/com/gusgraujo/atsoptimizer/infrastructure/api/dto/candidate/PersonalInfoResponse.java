package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

public record PersonalInfoResponse(

        String name,
        String email,
        String phone,
        String location,
        String linkedin,
        String github

) {
}
