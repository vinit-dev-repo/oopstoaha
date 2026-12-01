package com.oopstoaha.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordPolicyTests {

    @Test
    void acceptsALongUnrelatedPassphrase() {
        assertThat(PasswordPolicy.violation("correct horse battery", "asha@example.com")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"short", "Password123", "aaaaaaaaaaaa", "1234567890"})
    void rejectsShortCommonOrRepetitivePasswords(String password) {
        assertThat(PasswordPolicy.violation(password, "asha@example.com")).isPresent();
    }

    @Test
    void rejectsPasswordsContainingTheEmailName() {
        assertThat(PasswordPolicy.violation("asha.verma-2026", "asha.verma@example.com")).isPresent();
    }

    @Test
    void rejectsPasswordsLongerThanTheLimit() {
        assertThat(PasswordPolicy.violation("ab1".repeat(50), "asha@example.com")).isPresent();
    }
}
