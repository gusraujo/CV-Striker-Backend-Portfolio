package com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LinkedInSnapshotFromUrlRequest(
        @NotBlank(message = "URL do LinkedIn é obrigatória")
        @Pattern(
                regexp = "https://(www\\.)?linkedin\\.com/in/.+",
                message = "URL inválida. Use o formato https://www.linkedin.com/in/seu-perfil"
        )
        String url
) {}
