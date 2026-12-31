
package com.zeroplate.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AttendanceConsumptionEdgeCaseIntegrationTest
        extends IntegrationTestConfiguration {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HttpResponse<String> send(
            String method,
            String path,
            String body,
            String token) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + path))
                .header("Content-Type", "application/json");

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        if ("GET".equals(method)) {
            builder.GET();
        } else {
            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                            body == null ? "" : body
                    )
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private void register(
            String name,
            String email,
            String password) throws Exception {

        String body = """
                {
                    "fullName": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(name, email, password);

        HttpResponse<String> response = send(
                "POST",
                "/api/users/register",
                body,
                null
        );

        assertEquals(201, response.statusCode(), response.body());
    }

    private String login(String email, String password)
            throws Exception {

        String body = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        HttpResponse<String> response = send(
                "POST",
                "/api/auth/login",
                body,
                null
        );

        assertEquals(200, response.statusCode(), response.body());

        return mapper.readTree(response.body())
                .get("token").asText();
    }

    private long getUserId(String email) {

        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                Long.class,
                email
        );

        assertNotNull(id);
        return id;
    }

    private long createMeal(String managerToken) throws Exception {

        LocalDate mealDate = LocalDate.now().plusDays(
                30 + Math.floorMod(System.nanoTime(), 1000)
        );

        LocalDateTime deadline = mealDate.minusDays(1).atTime(8, 0);

        String body = """
                {
                    "title": "Attendance Consumption Test",
                    "description": "Testing attendance and consumption",
                    "mealDate": "%s",
                    "mealType": "BREAKFAST",
                    "votingDeadline": "%s"
                }
                """.formatted(mealDate, deadline);

        HttpResponse<String> response = send(
                "POST",
                "/api/meals",
                body,
                managerToken
        );

        assertEquals(201, response.statusCode(), response.body());

        return mapper.readTree(response.body())
                .get("id").asLong();
    }

    @Test
    void attendanceAndConsumptionEdgeCases() throws Exception {

        String unique = UUID.randomUUID()
                .toString().replace("-", "");

        String managerEmail = "attendance-manager-" + unique + "@test.com";
        String secondManagerEmail = "attendance-manager2-" + unique + "@test.com";
        String studentEmail = "attendance-student-" + unique + "@test.com";

        String password = "AttendanceTest@123";

        // 1. Register users.

        register("Attendance Manager", managerEmail, password);
        register("Second Manager", secondManagerEmail, password);
        register("Attendance Student", studentEmail, password);

        // 2. Promote both manager accounts.

        int firstUpdated = jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                managerEmail
        );

        int secondUpdated = jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                secondManagerEmail
        );

        assertEquals(1, firstUpdated);
        assertEquals(1, secondUpdated);

        // 3. Login.

        String managerToken = login(managerEmail, password);
        String secondManagerToken = login(secondManagerEmail, password);
        String studentToken = login(studentEmail, password);

        long studentId = getUserId(studentEmail);

        // 4. Create a meal.

        long mealId = createMeal(managerToken);

        String attendancePath =
                "/api/meals/" + mealId + "/attendance";

        String consumptionPath =
                "/api/meals/" + mealId + "/consumption";

        // 5. Manager marks student PRESENT.

        String presentBody = """
                {
                    "studentId": %d,
                    "status": "PRESENT"
                }
                """.formatted(studentId);

        HttpResponse<String> presentResponse = send(
                "POST",
                attendancePath,
                presentBody,
                managerToken
        );

        assertEquals(
                200,
                presentResponse.statusCode(),
                presentResponse.body()
        );

        // 6. Manager updates the same student's attendance to ABSENT.

        String absentBody = """
                {
                    "studentId": %d,
                    "status": "ABSENT"
                }
                """.formatted(studentId);

        HttpResponse<String> absentResponse = send(
                "POST",
                attendancePath,
                absentBody,
                managerToken
        );

        assertEquals(
                200,
                absentResponse.statusCode(),
                absentResponse.body()
        );

        // 7. Verify attendance retrieval.

        HttpResponse<String> attendanceList = send(
                "GET",
                attendancePath,
                null,
                managerToken
        );

        assertEquals(
                200,
                attendanceList.statusCode(),
                attendanceList.body()
        );

        JsonNode attendanceJson = mapper.readTree(attendanceList.body());

        assertTrue(attendanceJson.isArray());
        assertEquals(1, attendanceJson.size());

        // 8. Invalid student ID must return 404.

        String invalidStudentBody = """
                {
                    "studentId": 9223372036854775807,
                    "status": "PRESENT"
                }
                """;

        HttpResponse<String> invalidStudentResponse = send(
                "POST",
                attendancePath,
                invalidStudentBody,
                managerToken
        );

        assertEquals(404, invalidStudentResponse.statusCode());

        // 9. Student cannot access attendance records.

        HttpResponse<String> studentAttendance = send(
                "GET",
                attendancePath,
                null,
                studentToken
        );

        assertEquals(403, studentAttendance.statusCode());

        // 10. Equal prepared and leftover servings are valid.

        String equalConsumptionBody = """
                {
                    "preparedServings": 100,
                    "leftoverServings": 100
                }
                """;

        HttpResponse<String> equalConsumption = send(
                "POST",
                consumptionPath,
                equalConsumptionBody,
                managerToken
        );

        assertEquals(
                200,
                equalConsumption.statusCode(),
                equalConsumption.body()
        );

        // 11. Negative prepared servings must be rejected.

        String negativePreparedBody = """
                {
                    "preparedServings": -10,
                    "leftoverServings": 0
                }
                """;

        HttpResponse<String> negativePrepared = send(
                "POST",
                consumptionPath,
                negativePreparedBody,
                managerToken
        );

        assertEquals(400, negativePrepared.statusCode());

        // 12. Negative leftover servings must be rejected.

        String negativeLeftoverBody = """
                {
                    "preparedServings": 100,
                    "leftoverServings": -5
                }
                """;

        HttpResponse<String> negativeLeftover = send(
                "POST",
                consumptionPath,
                negativeLeftoverBody,
                managerToken
        );

        assertEquals(400, negativeLeftover.statusCode());

        // 13. Another manager cannot access consumption.

        HttpResponse<String> otherManagerConsumption = send(
                "GET",
                consumptionPath,
                null,
                secondManagerToken
        );

        assertEquals(403, otherManagerConsumption.statusCode());

        // 14. Owner cancels the meal.

        HttpResponse<String> cancelResponse = send(
                "PATCH",
                "/api/meals/" + mealId + "/cancel",
                null,
                managerToken
        );

        assertEquals(
                200,
                cancelResponse.statusCode(),
                cancelResponse.body()
        );

        // 15. Cancelled meal cannot accept new consumption records.

        String normalConsumptionBody = """
                {
                    "preparedServings": 100,
                    "leftoverServings": 20
                }
                """;

        HttpResponse<String> cancelledConsumption = send(
                "POST",
                consumptionPath,
                normalConsumptionBody,
                managerToken
        );

        assertEquals(400, cancelledConsumption.statusCode());

        // 16. Cancelled meal cannot accept attendance updates.

        HttpResponse<String> cancelledAttendance = send(
                "POST",
                attendancePath,
                presentBody,
                managerToken
        );

        assertEquals(400, cancelledAttendance.statusCode());
    }
}
