package com.gusgraujo.atsoptimizer.application.port;

public interface EmailPort {
    void sendPasswordReset(String toEmail, String resetLink);
    void sendWelcome(String toEmail, String name);
    void sendEmailConfirmation(String toEmail, String name, String confirmLink);
}
