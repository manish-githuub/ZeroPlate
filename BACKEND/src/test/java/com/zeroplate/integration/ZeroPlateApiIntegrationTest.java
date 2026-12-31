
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
class ZeroPlateApiIntegrationTest extends IntegrationTestConfiguration {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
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

    private void registerUser(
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
                "POST", "/api/users/register", body, null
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
                "POST", "/api/auth/login", body, null
        );

        assertEquals(200, response.statusCode(), response.body());

        return objectMapper.readTree(response.body())
                .get("token").asText();
    }

    private void promoteToManager(String email) {

        int updated = jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                email
        );

        assertEquals(1, updated);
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
                10 + Math.floorMod(System.nanoTime(), 1000)
        );

        LocalDateTime deadline = mealDate.minusDays(1).atTime(8, 0);

        String body = """
                {
                    "title": "Integration Test Lunch",
                    "description": "Testing complete API flow",
                    "mealDate": "%s",
                    "mealType": "LUNCH",
                    "votingDeadline": "%s"
                }
                """.formatted(mealDate, deadline);

        HttpResponse<String> response = send(
                "POST", "/api/meals", body, managerToken
        );

        assertEquals(201, response.statusCode(), response.body());

        long mealId = objectMapper.readTree(response.body())
                .get("id").asLong();

        assertTrue(mealId > 0);

        return mealId;
    }

    @Test
    void completeStudentManagerApiFlow() throws Exception {

        String uniqueId = UUID.randomUUID()
                .toString().replace("-", "");

        String managerEmail = "manager-" + uniqueId + "@test.com";
        String secondManagerEmail = "manager2-" + uniqueId + "@test.com";
        String studentEmail = "student-" + uniqueId + "@test.com";

        String password = "IntegrationTest@123";

        // 1. Register users.

        registerUser("Integration Manager", managerEmail, password);
        registerUser("Second Manager", secondManagerEmail, password);
        registerUser("Integration Student", studentEmail, password);

        // 2. Promote two accounts to MANAGER.

        promoteToManager(managerEmail);
        promoteToManager(secondManagerEmail);

        // 3. Login and obtain JWT tokens.

        String managerToken = login(managerEmail, password);
        String secondManagerToken = login(secondManagerEmail, password);
        String studentToken = login(studentEmail, password);

        assertNotNull(managerToken);
        assertNotNull(secondManagerToken);
        assertNotNull(studentToken);

        long studentId = getUserId(studentEmail);

        // 4. Unauthenticated request must return 401.

        HttpResponse<String> unauthorized = send(
                "GET", "/api/meals", null, null
        );

        assertEquals(401, unauthorized.statusCode());

        // 5. Manager creates a meal.

        long mealId = createMeal(managerToken);

        // 6. Student casts YES vote.

        HttpResponse<String> voteResponse = send(
                "POST",
                "/api/meals/" + mealId + "/votes",
                """
                {"vote":"YES"}
                """,
                studentToken
        );

        assertEquals(200, voteResponse.statusCode(), voteResponse.body());

        // 7. Manager checks vote summary.

        HttpResponse<String> summaryResponse = send(
                "GET",
                "/api/meals/" + mealId + "/votes/summary",
                null,
                managerToken
        );

        assertEquals(200, summaryResponse.statusCode());

        JsonNode summary = objectMapper.readTree(summaryResponse.body());

        assertEquals(1, summary.get("yesVotes").asInt());

        // 8. Student cannot create a meal.

        LocalDate anotherDate = LocalDate.now().plusDays(20);

        String anotherMealBody = """
                {
                    "title": "Unauthorized Meal",
                    "description": "Student should not create this",
                    "mealDate": "%s",
                    "mealType": "DINNER",
                    "votingDeadline": "%s"
                }
                """.formatted(
                anotherDate,
                anotherDate.minusDays(1).atTime(8, 0)
        );

        HttpResponse<String> forbiddenMeal = send(
                "POST", "/api/meals", anotherMealBody, studentToken
        );

        assertEquals(403, forbiddenMeal.statusCode());

        // 9. Manager can list meals.

        HttpResponse<String> mealsResponse = send(
                "GET", "/api/meals", null, managerToken
        );

        assertEquals(200, mealsResponse.statusCode());

        // 10. Manager marks student PRESENT.

        String attendanceBody = """
                {
                    "studentId": %d,
                    "status": "PRESENT"
                }
                """.formatted(studentId);

        HttpResponse<String> attendanceResponse = send(
                "POST",
                "/api/meals/" + mealId + "/attendance",
                attendanceBody,
                managerToken
        );

        assertEquals(
                200,
                attendanceResponse.statusCode(),
                attendanceResponse.body()
        );

        // 11. Manager retrieves attendance.

        HttpResponse<String> attendanceList = send(
                "GET",
                "/api/meals/" + mealId + "/attendance",
                null,
                managerToken
        );

        assertEquals(200, attendanceList.statusCode());

        // 12. Student cannot mark attendance.

        HttpResponse<String> studentAttendance = send(
                "POST",
                "/api/meals/" + mealId + "/attendance",
                attendanceBody,
                studentToken
        );

        assertEquals(403, studentAttendance.statusCode());

        // 13. Manager records food consumption.

        String consumptionBody = """
                {
                    "preparedServings": 100,
                    "leftoverServings": 15
                }
                """;

        HttpResponse<String> consumptionResponse = send(
                "POST",
                "/api/meals/" + mealId + "/consumption",
                consumptionBody,
                managerToken
        );

        assertEquals(
                200,
                consumptionResponse.statusCode(),
                consumptionResponse.body()
        );

        // 14. Manager retrieves consumption.

        HttpResponse<String> consumptionList = send(
                "GET",
                "/api/meals/" + mealId + "/consumption",
                null,
                managerToken
        );

        assertEquals(200, consumptionList.statusCode());

        // 15. Invalid consumption must be rejected.

        String invalidConsumption = """
                {
                    "preparedServings": 100,
                    "leftoverServings": 120
                }
                """;

        HttpResponse<String> invalidConsumptionResponse = send(
                "POST",
                "/api/meals/" + mealId + "/consumption",
                invalidConsumption,
                managerToken
        );

        assertEquals(400, invalidConsumptionResponse.statusCode());

        // 16. Manager gets demand forecast.

        HttpResponse<String> forecastResponse = send(
                "GET",
                "/api/meals/" + mealId + "/forecast",
                null,
                managerToken
        );

        assertEquals(
                200,
                forecastResponse.statusCode(),
                forecastResponse.body()
        );

        JsonNode forecast = objectMapper.readTree(forecastResponse.body());

        assertTrue(forecast.get("predictedServings").asInt() > 0);

        // 17. Student cannot access manager forecast.

        HttpResponse<String> studentForecast = send(
                "GET",
                "/api/meals/" + mealId + "/forecast",
                null,
                studentToken
        );

        assertEquals(403, studentForecast.statusCode());

        // 18. Another manager cannot access this meal's attendance.

        HttpResponse<String> ownershipAttendance = send(
                "GET",
                "/api/meals/" + mealId + "/attendance",
                null,
                secondManagerToken
        );

        assertEquals(403, ownershipAttendance.statusCode());

        // 19. Another manager cannot access consumption.

        HttpResponse<String> ownershipConsumption = send(
                "GET",
                "/api/meals/" + mealId + "/consumption",
                null,
                secondManagerToken
        );

        assertEquals(403, ownershipConsumption.statusCode());

        // 20. Another manager cannot access forecast.

        HttpResponse<String> ownershipForecast = send(
                "GET",
                "/api/meals/" + mealId + "/forecast",
                null,
                secondManagerToken
        );

        assertEquals(403, ownershipForecast.statusCode());

        // 21. Another manager cannot cancel this meal.

        HttpResponse<String> ownershipCancel = send(
                "PATCH",
                "/api/meals/" + mealId + "/cancel",
                null,
                secondManagerToken
        );

        assertEquals(403, ownershipCancel.statusCode());

        // 22. Owner cancels the meal.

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

        // 23. Cancelled meal rejects attendance recording.

        HttpResponse<String> cancelledAttendance = send(
                "POST",
                "/api/meals/" + mealId + "/attendance",
                attendanceBody,
                managerToken
        );

        assertEquals(400, cancelledAttendance.statusCode());

        // 24. Cancelled meal rejects consumption recording.

        HttpResponse<String> cancelledConsumption = send(
                "POST",
                "/api/meals/" + mealId + "/consumption",
                consumptionBody,
                managerToken
        );

        assertEquals(400, cancelledConsumption.statusCode());
    }
}
