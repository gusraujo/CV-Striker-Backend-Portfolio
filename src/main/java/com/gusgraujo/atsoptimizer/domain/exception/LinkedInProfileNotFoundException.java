package com.gusgraujo.atsoptimizer.domain.exception;

public class LinkedInProfileNotFoundException extends RuntimeException {
    public LinkedInProfileNotFoundException(String userId) {
        super("Nenhum snapshot de perfil LinkedIn encontrado para o usuário: " + userId);
    }
}
