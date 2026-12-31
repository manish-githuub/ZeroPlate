
package com.zeroplate.integration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthenticationSecurityEdgeCaseIntegrationTest
        extends IntegrationTestConfiguration {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private final String password = "SecurityTest@123";

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HttpResponse<String> send(
            String method,
            String path,
            String body,
            String authorization) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + path))
                .header("Content-Type", "application/json");

        if (authorization != null) {
            builder.header("Authorization", authorization);
        }

        if ("GET".equals(method)) {
            builder.GET();
        } else {
            builder.method(method,
                    HttpRequest.BodyPublishers.ofString(
                            body == null ? "" : body));
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> register(
            String name, String email, String pass) throws Exception {

        String body = """
                {
                    "fullName": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(name, email, pass);

        return send("POST", "/api/users/register", body, null);
    }

    private String login(String email, String pass) throws Exception {

        String body = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, pass);

        HttpResponse<String> response =
                send("POST", "/api/auth/login", body, null);

        assertEquals(200, response.statusCode(), response.body());

        return mapper.readTree(response.body())
                .get("token").asText();
    }

    @Test
    void authenticationAndJwtSecurityEdgeCases() throws Exception {

        String unique = UUID.randomUUID()
                .toString().replace("-", "");

        String studentEmail = "security-" + unique + "@test.com";
        String adminEmail = "admin-" + unique + "@test.com";

        // 1. Valid student registration.

        HttpResponse<String> registration = register(
                "Security Student", studentEmail, password);

        assertEquals(201, registration.statusCode(),
                registration.body());

        // 2. Duplicate email registration -> 409.

        HttpResponse<String> duplicate = register(
                "Duplicate Student", studentEmail, password);

        assertEquals(409, duplicate.statusCode());

        // 3. Invalid email -> 400.

        HttpResponse<String> invalidEmail = register(
                "Invalid Email", "not-an-email", password);

        assertEquals(400, invalidEmail.statusCode());

        // 4. Short password -> 400.

        HttpResponse<String> shortPassword = register(
                "Short Password",
                "short-" + unique + "@test.com",
                "123");

        assertEquals(400, shortPassword.statusCode());

        // 5. Wrong password -> 401.

        String wrongPasswordBody = """
                {
                    "email": "%s",
                    "password": "WrongPassword@123"
                }
                """.formatted(studentEmail);

        HttpResponse<String> wrongPassword = send(
                "POST", "/api/auth/login",
                wrongPasswordBody, null);

        assertEquals(401, wrongPassword.statusCode());

        // 6. Non-existent email -> 401.

        String unknownEmailBody = """
                {
                    "email": "unknown-%s@test.com",
                    "password": "%s"
                }
                """.formatted(unique, password);

        HttpResponse<String> unknownEmail = send(
                "POST", "/api/auth/login",
                unknownEmailBody, null);

        assertEquals(401, unknownEmail.statusCode());

        // 7. Valid login.

        String studentToken = login(studentEmail, password);
        HttpResponse<String> currentStudent = send(
                "GET", "/api/users/me",
                null, "Bearer " + studentToken);
        assertEquals(200, currentStudent.statusCode(), currentStudent.body());
        JsonNode student = mapper.readTree(currentStudent.body());
        assertTrue(student.get("id").isIntegralNumber());
        assertEquals("Security Student", student.get("fullName").asText());
        assertEquals(studentEmail, student.get("email").asText());
        assertEquals("STUDENT", student.get("role").asText());

        // 8. Missing JWT token -> 401.

        HttpResponse<String> missingToken = send(
                "GET", "/api/users/me", null, null);

        assertEquals(401, missingToken.statusCode());

        // 9. Invalid JWT token -> 401.

        HttpResponse<String> invalidToken = send(
                "GET", "/api/users/me",
                null, "Bearer invalid.jwt.token");

        assertEquals(401, invalidToken.statusCode());

        // 10. Malformed Bearer token -> 401.

        HttpResponse<String> malformedToken = send(
                "GET", "/api/users/me",
                null, "Bearer");

        assertEquals(401, malformedToken.statusCode());

        // 11. Expired JWT token -> 401.

        String expiredToken = JWT.create()
                .withSubject("999")
                .withClaim("email", studentEmail)
                .withClaim("role", "STUDENT")
                .withIssuedAt(Date.from(
                        Instant.now().minusSeconds(7200)))
                .withExpiresAt(Date.from(
                        Instant.now().minusSeconds(3600)))
                .sign(Algorithm.HMAC256(jwtSecret));

        HttpResponse<String> expired = send(
                "GET", "/api/users/me",
                null, "Bearer " + expiredToken);

        assertEquals(401, expired.statusCode());

        // 12. Student accessing ADMIN-only endpoint -> 403.

        HttpResponse<String> adminAccess = send(
                "GET", "/api/users/count",
                null, "Bearer " + studentToken);

        assertEquals(403, adminAccess.statusCode());

        // 13. Promote another user to ADMIN and verify access.

        HttpResponse<String> adminRegistration = register(
                "Security Admin", adminEmail, password);

        assertEquals(201, adminRegistration.statusCode());

        int updated = jdbcTemplate.update(
                "UPDATE users SET role = 'ADMIN' WHERE email = ?",
                adminEmail);

        assertEquals(1, updated);

        String adminToken = login(adminEmail, password);

        HttpResponse<String> adminSuccess = send(
                "GET", "/api/users/count",
                null, "Bearer " + adminToken);

        assertEquals(200, adminSuccess.statusCode(),
                adminSuccess.body());
    }

    @Test
    void studentListingIsManagerOnlyAndReturnsSafeStudentDtos()
            throws Exception {

        String unique = UUID.randomUUID()
                .toString().replace("-", "");
        String managerEmail = "students-manager-" + unique + "@test.com";
        String studentEmail = "listed-student-" + unique + "@test.com";
        String adminEmail = "students-admin-" + unique + "@test.com";

        assertEquals(201, register(
                "Students Manager", managerEmail, password).statusCode());
        assertEquals(201, register(
                "Listed Student", studentEmail, password).statusCode());
        assertEquals(201, register(
                "Students Admin", adminEmail, password).statusCode());

        assertEquals(1, jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                managerEmail));
        assertEquals(1, jdbcTemplate.update(
                "UPDATE users SET role = 'ADMIN' WHERE email = ?",
                adminEmail));

        String studentsPath = "/api/users/students";
        String managerToken = login(managerEmail, password);
        String studentToken = login(studentEmail, password);

        HttpResponse<String> currentManager = send(
                "GET", "/api/users/me",
                null, "Bearer " + managerToken);
        assertEquals(200, currentManager.statusCode(), currentManager.body());
        JsonNode manager = mapper.readTree(currentManager.body());
        assertTrue(manager.get("id").isIntegralNumber());
        assertEquals("Students Manager", manager.get("fullName").asText());
        assertEquals(managerEmail, manager.get("email").asText());
        assertEquals("MANAGER", manager.get("role").asText());

        HttpResponse<String> denied = send(
                "GET", studentsPath, null, "Bearer " + studentToken);
        assertEquals(403, denied.statusCode());

        HttpResponse<String> response = send(
                "GET", studentsPath, null, "Bearer " + managerToken);

        assertEquals(200, response.statusCode(), response.body());
        JsonNode students = mapper.readTree(response.body());
        assertTrue(students.isArray());
        assertTrue(java.util.stream.StreamSupport.stream(
                        students.spliterator(), false)
                .anyMatch(user -> studentEmail.equals(
                        user.path("email").asText())));
        assertTrue(java.util.stream.StreamSupport.stream(
                        students.spliterator(), false)
                .allMatch(user ->
                        "STUDENT".equals(user.path("role").asText())
                                && !user.has("passwordHash")
                                && !user.has("password")));
        assertFalse(java.util.stream.StreamSupport.stream(
                        students.spliterator(), false)
                .anyMatch(user -> managerEmail.equals(
                        user.path("email").asText())
                        || adminEmail.equals(user.path("email").asText())));
    }

    @Test
    void roleChangesInvalidateJwtWithStaleAuthorities() throws Exception {
        String email = "role-change-"
                + UUID.randomUUID().toString().replace("-", "")
                + "@test.com";

        assertEquals(201, register("Role Change User", email, password)
                .statusCode());
        assertEquals(1, jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?", email));

        String managerToken = login(email, password);

        assertEquals(1, jdbcTemplate.update(
                "UPDATE users SET role = 'STUDENT' WHERE email = ?", email));
        HttpResponse<String> staleRoleAccess = send(
                "GET", "/api/users/students", null,
                "Bearer " + managerToken);
        assertEquals(401, staleRoleAccess.statusCode());

        String studentToken = login(email, password);
        HttpResponse<String> currentRoleAccess = send(
                "GET", "/api/users/students", null,
                "Bearer " + studentToken);
        assertEquals(403, currentRoleAccess.statusCode());
    }
}
