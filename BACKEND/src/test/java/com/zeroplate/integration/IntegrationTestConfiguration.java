package com.zeroplate.integration;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.UUID;

abstract class IntegrationTestConfiguration {

    private static final String JWT_SECRET =
            UUID.randomUUID() + UUID.randomUUID().toString();

    @DynamicPropertySource
    static void registerJwtSecret(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret", () -> JWT_SECRET);
    }
}
