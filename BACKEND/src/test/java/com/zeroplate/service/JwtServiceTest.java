package com.zeroplate.service;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String VALID_TEST_SECRET =
            UUID.randomUUID() + UUID.randomUUID().toString();

    @Test
    void rejectsSigningSecretShorterThanThirtyTwoBytes() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService("too-short", 3_600_000));
    }

    @Test
    void rejectsNonPositiveTokenLifetime() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService(VALID_TEST_SECRET, 0));
    }
}
