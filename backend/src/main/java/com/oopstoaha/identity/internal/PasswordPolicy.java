package com.oopstoaha.identity.internal;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Length over composition rules, plus a short deny-list. A breached-password lookup is added with the email adapter. */
final class PasswordPolicy {

    static final int MIN_LENGTH = 10;
    static final int MAX_LENGTH = 128;

    private static final Set<String> COMMON = Set.of(
            "password123", "1234567890", "qwertyuiop", "iloveyou123", "password1234", "0123456789", "1q2w3e4r5t");

    private PasswordPolicy() {
    }

    /** Returns the reason the password is rejected, or empty when it is acceptable. */
    static Optional<String> violation(String password, String email) {
        if (password == null || password.length() < MIN_LENGTH) {
            return Optional.of("Use at least " + MIN_LENGTH + " characters.");
        }
        if (password.length() > MAX_LENGTH) {
            return Optional.of("Use at most " + MAX_LENGTH + " characters.");
        }
        String lower = password.toLowerCase(Locale.ROOT);
        if (COMMON.contains(lower) || lower.chars().distinct().count() < 4) {
            return Optional.of("That password is too easy to guess.");
        }
        String localPart = email == null ? "" : email.toLowerCase(Locale.ROOT).split("@")[0];
        if (localPart.length() >= 4 && lower.contains(localPart)) {
            return Optional.of("Do not use your email address in your password.");
        }
        return Optional.empty();
    }
}
