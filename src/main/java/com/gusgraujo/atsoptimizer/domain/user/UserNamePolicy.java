package com.gusgraujo.atsoptimizer.domain.user;

import java.util.Locale;

public final class UserNamePolicy {

    private UserNamePolicy() {
    }

    public static String normalizePersistedName(String name, String email) {
        if (name == null) {
            return null;
        }

        String trimmed = name.trim();
        if (trimmed.isBlank()) {
            return null;
        }

        if (email == null || email.isBlank()) {
            return trimmed;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String normalizedName = trimmed.toLowerCase(Locale.ROOT);
        String localPart = extractLocalPart(normalizedEmail);

        if (normalizedName.equals(normalizedEmail)) {
            return null;
        }

        if (normalizedName.equals(localPart) && looksLikeGeneratedEmailHandle(localPart)) {
            return null;
        }

        return trimmed;
    }

    public static boolean isDerivedEmailFallback(String name, String email) {
        return normalizePersistedName(name, email) == null
                && name != null
                && !name.isBlank();
    }

    private static String extractLocalPart(String email) {
        int atIndex = email.indexOf('@');
        return atIndex >= 0 ? email.substring(0, atIndex) : email;
    }

    private static boolean looksLikeGeneratedEmailHandle(String localPart) {
        for (int i = 0; i < localPart.length(); i++) {
            char current = localPart.charAt(i);
            if (Character.isDigit(current) || current == '.' || current == '_' || current == '-' || current == '+') {
                return true;
            }
        }
        return false;
    }
}
