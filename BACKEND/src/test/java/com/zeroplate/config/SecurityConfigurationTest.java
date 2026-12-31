package com.zeroplate.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityConfigurationTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void acceptsExactHttpAndHttpsOrigins() {
        assertDoesNotThrow(() -> securityConfig.corsConfigurationSource(
                "https://app.example.com,http://localhost:5500", false));
    }

    @Test
    void rejectsWildcardAndMalformedCorsOrigins() {
        assertThrows(IllegalArgumentException.class,
                () -> securityConfig.corsConfigurationSource("*", false));
        assertThrows(IllegalArgumentException.class,
                () -> securityConfig.corsConfigurationSource(
                        "https://app.example.com/path", false));
        assertThrows(IllegalArgumentException.class,
                () -> securityConfig.corsConfigurationSource(
                        "http://app.example.com", true));
    }
}
