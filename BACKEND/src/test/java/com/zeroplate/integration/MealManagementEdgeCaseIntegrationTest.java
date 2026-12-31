
package com.zeroplate.integration;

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
class MealManagementEdgeCaseIntegrationTest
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
            String method, String path, String body, String token)
            throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + path))
                .header("Content-Type", "application/json");

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        if ("GET".equals(method)) {
            builder.GET();
        } else {
            builder.method(method,
                    HttpRequest.BodyPublishers.ofString(
                            body == null ? "" : body));
        }

        return client.send(builder.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private void register(String name, String email, String password)
            throws Exception {

        String body = """
                {
                    "fullName": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(name, email, password);

        HttpResponse<String> response = send(
                "POST", "/api/users/register", body, null);

        assertEquals(201, response.statusCode(), response.body());
    }

    private String login(String email, String password) throws Exception {

        String body = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        HttpResponse<String> response = send(
                "POST", "/api/auth/login", body, null);

        assertEquals(200, response.statusCode(), response.body());

        return mapper.readTree(response.body()).get("token").asText();
    }

    private void promoteManager(String email) {

        int updated = jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                email);

        assertEquals(1, updated);
    }

    private long createMeal(
            String token,
            LocalDate date,
            String type,
            LocalDateTime deadline) throws Exception {

        String body = """
                {
                    "title": "Meal Edge Test",
                    "description": "Testing meal management",
                    "mealDate": "%s",
                    "mealType": "%s",
                    "votingDeadline": "%s"
                }
                """.formatted(date, type, deadline);

        HttpResponse<String> response = send(
                "POST", "/api/meals", body, token);

        assertEquals(201, response.statusCode(), response.body());

        return mapper.readTree(response.body()).get("id").asLong();
    }

    private String updateBody(
            String title,
            LocalDate date,
            String type,
            LocalDateTime deadline) {

        return """
                {
                    "title": "%s",
                    "description": "Updated meal details",
                    "mealDate": "%s",
                    "mealType": "%s",
                    "votingDeadline": "%s"
                }
                """.formatted(title, date, type, deadline);
    }

    @Test
    void mealManagementEdgeCases() throws Exception {

        String unique = UUID.randomUUID().toString().replace("-", "");

        String managerEmail = "meal-manager-" + unique + "@test.com";
        String secondManagerEmail = "meal-manager2-" + unique + "@test.com";
        String password = "MealTest@123";

        // 1. Register managers.

        register("Meal Manager", managerEmail, password);
        register("Second Meal Manager", secondManagerEmail, password);

        promoteManager(managerEmail);
        promoteManager(secondManagerEmail);

        String managerToken = login(managerEmail, password);
        String secondManagerToken = login(secondManagerEmail, password);

        LocalDate today = LocalDate.now();

        // 2. Create initial meal.

        LocalDate date1 = today.plusDays(10);
        LocalDateTime deadline1 = date1.minusDays(1).atTime(8, 0);

        long mealId = createMeal(
                managerToken, date1, "LUNCH", deadline1);

        // 3. Duplicate date + meal type -> 409.

        String duplicateBody = updateBody(
                "Duplicate Meal",
                date1,
                "LUNCH",
                deadline1);

        HttpResponse<String> duplicate = send(
                "POST",
                "/api/meals",
                duplicateBody,
                managerToken);

        assertEquals(409, duplicate.statusCode());

        // 4. Past meal date -> 400.

        LocalDate pastDate = today.minusDays(1);

        HttpResponse<String> pastMeal = send(
                "POST",
                "/api/meals",
                updateBody(
                        "Past Meal",
                        pastDate,
                        "DINNER",
                        pastDate.atTime(8, 0)),
                managerToken);

        assertEquals(400, pastMeal.statusCode());

        // 5. Voting deadline in past -> 400.

        HttpResponse<String> pastDeadline = send(
                "POST",
                "/api/meals",
                updateBody(
                        "Past Deadline",
                        today.plusDays(12),
                        "DINNER",
                        LocalDateTime.now().minusHours(1)),
                managerToken);

        assertEquals(400, pastDeadline.statusCode());

        // 6. Deadline after meal date -> 400.

        LocalDate date2 = today.plusDays(15);

        HttpResponse<String> invalidDeadline = send(
                "POST",
                "/api/meals",
                updateBody(
                        "Invalid Deadline",
                        date2,
                        "DINNER",
                        date2.plusDays(1).atTime(8, 0)),
                managerToken);

        assertEquals(400, invalidDeadline.statusCode());

        // 7. Invalid meal type -> 400.

        LocalDate date3 = today.plusDays(18);

        HttpResponse<String> invalidType = send(
                "POST",
                "/api/meals",
                updateBody(
                        "Invalid Type",
                        date3,
                        "SNACK",
                        date3.minusDays(1).atTime(8, 0)),
                managerToken);

        assertEquals(400, invalidType.statusCode());

        // 8. Non-owner manager cannot update meal -> 403.

        LocalDate updateDate = today.plusDays(11);

        HttpResponse<String> ownership = send(
                "PUT",
                "/api/meals/" + mealId,
                updateBody(
                        "Unauthorized Update",
                        updateDate,
                        "LUNCH",
                        updateDate.minusDays(1).atTime(8, 0)),
                secondManagerToken);

        assertEquals(403, ownership.statusCode());

        // 9. Owner can update OPEN meal -> 200.

        HttpResponse<String> validUpdate = send(
                "PUT",
                "/api/meals/" + mealId,
                updateBody(
                        "Successfully Updated Meal",
                        updateDate,
                        "LUNCH",
                        updateDate.minusDays(1).atTime(8, 0)),
                managerToken);

        assertEquals(200, validUpdate.statusCode(), validUpdate.body());

        // 10. CLOSED meal cannot be updated -> 400.

        jdbcTemplate.update(
                "UPDATE meals SET status = 'CLOSED' WHERE id = ?",
                mealId);

        LocalDate closedUpdateDate = today.plusDays(13);

        HttpResponse<String> closedUpdate = send(
                "PUT",
                "/api/meals/" + mealId,
                updateBody(
                        "Closed Meal Update",
                        closedUpdateDate,
                        "LUNCH",
                        closedUpdateDate.minusDays(1).atTime(8, 0)),
                managerToken);

        assertEquals(400, closedUpdate.statusCode());

        // 11. Create another meal for cancellation test.

        LocalDate cancelDate = today.plusDays(20);

        long cancelledMealId = createMeal(
                managerToken,
                cancelDate,
                "DINNER",
                cancelDate.minusDays(1).atTime(8, 0));

        HttpResponse<String> cancel = send(
                "PATCH",
                "/api/meals/" + cancelledMealId + "/cancel",
                null,
                managerToken);

        assertEquals(200, cancel.statusCode(), cancel.body());

        // 12. CANCELLED meal cannot be updated -> 400.

        LocalDate cancelledUpdateDate = today.plusDays(22);

        HttpResponse<String> cancelledUpdate = send(
                "PUT",
                "/api/meals/" + cancelledMealId,
                updateBody(
                        "Cancelled Meal Update",
                        cancelledUpdateDate,
                        "DINNER",
                        cancelledUpdateDate.minusDays(1).atTime(8, 0)),
                managerToken);

        assertEquals(400, cancelledUpdate.statusCode());
    }
}
