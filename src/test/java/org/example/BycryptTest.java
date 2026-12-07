package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BycryptTest {

    private final PasswordEncoder passwordEncoder =
        new BCryptPasswordEncoder();

    @Test
    void shouldEncodeAndMatchPassword() {
        String rawPassword = "Password123!";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(
            rawPassword,
            encodedPassword
        ));

        assertFalse(passwordEncoder.matches(
            "WrongPassword",
            encodedPassword
        ));
    }
}