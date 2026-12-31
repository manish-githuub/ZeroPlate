package com.zeroplate.integration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroplate.entity.User;
import com.zeroplate.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PasswordChangeIntegrationTest extends IntegrationTestConfiguration {

    private static final String INITIAL_PASSWORD = "InitialPass@123";
    private static final String NEW_PASSWORD = "ChangedPass@456";

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();
    private String email;
    private String token;

    @BeforeEach
    void createTestAccount() throws Exception {
        email = "password-change-"
                + UUID.randomUUID().toString().replace("-", "")
                + "@test.com";
        HttpResponse<String> registration = send(
                "POST",
                "/api/users/register",
                Map.of(
                        "fullName", "Password Change Test",
                        "email", email,
                        "password", INITIAL_PASSWORD),
                null);
        assertEquals(201, registration.statusCode(), registration.body());
        token = login(email, INITIAL_PASSWORD);
    }

    @Test
    void successfulChangeStoresBcryptAndInvalidatesPreviousTokens()
            throws Exception {
        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, NEW_PASSWORD, NEW_PASSWORD, token);

        assertEquals(204, response.statusCode(), response.body());
        assertTrue(response.body().isEmpty());

        User user = userRepository.findByEmail(email).orElseThrow();
        assertTrue(passwordEncoder.matches(
                NEW_PASSWORD, user.getPasswordHash()));
        assertFalse(passwordEncoder.matches(
                INITIAL_PASSWORD, user.getPasswordHash()));

        HttpResponse<String> oldSession = send(
                "GET", "/api/users/me", null, "Bearer " + token);
        assertEquals(401, oldSession.statusCode());

        String newToken = login(email, NEW_PASSWORD);
        HttpResponse<String> newSession = send(
                "GET", "/api/users/me", null, "Bearer " + newToken);
        assertEquals(200, newSession.statusCode(), newSession.body());
        JsonNode currentUser = mapper.readTree(newSession.body());
        assertEquals(email, currentUser.path("email").asText());
        assertFalse(currentUser.has("passwordHash"));
    }

    @Test
    void legacyTokenRemainsValidUntilPasswordChangeThenIsRevoked()
            throws Exception {
        User user = userRepository.findByEmail(email).orElseThrow();
        Date now = new Date();
        String legacyToken = JWT.create()
                .withSubject(user.getId().toString())
                .withClaim("email", email)
                .withClaim("role", user.getRole().name())
                .withIssuedAt(now)
                .withExpiresAt(Date.from(
                        Instant.now().plusSeconds(3600)))
                .sign(Algorithm.HMAC256(jwtSecret));

        assertEquals(200, send(
                "GET", "/api/users/me", null, "Bearer " + legacyToken)
                .statusCode());

        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, NEW_PASSWORD, NEW_PASSWORD, legacyToken);
        assertEquals(204, response.statusCode(), response.body());
        assertEquals(401, send(
                "GET", "/api/users/me", null, "Bearer " + legacyToken)
                .statusCode());
    }

    @Test
    void incorrectCurrentPasswordIsRejectedWithoutChangingPassword()
            throws Exception {
        HttpResponse<String> response = changePassword(
                "WrongPassword@123", NEW_PASSWORD, NEW_PASSWORD, token);

        assertEquals(401, response.statusCode());
        assertEquals(200, send(
                "GET", "/api/users/me", null, "Bearer " + token).statusCode());
        assertFalse(login(email, INITIAL_PASSWORD).isBlank());
    }

    @Test
    void mismatchedConfirmationIsRejected() throws Exception {
        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, NEW_PASSWORD, "OtherPass@789", token);

        assertEquals(400, response.statusCode());
        assertTrue(passwordEncoder.matches(
                INITIAL_PASSWORD,
                userRepository.findByEmail(email).orElseThrow()
                        .getPasswordHash()));
    }

    @Test
    void weakNewPasswordIsRejected() throws Exception {
        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, "short", "short", token);

        assertEquals(400, response.statusCode());
    }

    @Test
    void sameCurrentAndNewPasswordIsRejected() throws Exception {
        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, INITIAL_PASSWORD, INITIAL_PASSWORD, token);

        assertEquals(400, response.statusCode());
    }

    @Test
    void unauthenticatedPasswordChangeIsRejected() throws Exception {
        HttpResponse<String> response = changePassword(
                INITIAL_PASSWORD, NEW_PASSWORD, NEW_PASSWORD, null);

        assertEquals(401, response.statusCode());
    }

    private HttpResponse<String> changePassword(
            String currentPassword,
            String newPassword,
            String confirmNewPassword,
            String authorization) throws Exception {
        return send(
                "PUT",
                "/api/users/me/password",
                Map.of(
                        "currentPassword", currentPassword,
                        "newPassword", newPassword,
                        "confirmNewPassword", confirmNewPassword),
                authorization == null ? null : "Bearer " + authorization);
    }

    private String login(String userEmail, String password) throws Exception {
        HttpResponse<String> response = send(
                "POST",
                "/api/auth/login",
                Map.of("email", userEmail, "password", password),
                null);
        assertEquals(200, response.statusCode(), response.body());
        return mapper.readTree(response.body()).path("token").asText();
    }

    private HttpResponse<String> send(
            String method,
            String path,
            Object body,
            String authorization) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        if ("GET".equals(method)) {
            request.GET();
        } else {
            request.method(method, HttpRequest.BodyPublishers.ofString(
                    body == null ? "" : mapper.writeValueAsString(body)));
        }
        return client.send(
                request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
