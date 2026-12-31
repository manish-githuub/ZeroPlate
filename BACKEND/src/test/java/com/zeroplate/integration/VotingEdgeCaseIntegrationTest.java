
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
class VotingEdgeCaseIntegrationTest extends IntegrationTestConfiguration {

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
                "POST", "/api/users/register", body, null
        );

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
                "POST", "/api/auth/login", body, null
        );

        assertEquals(200, response.statusCode(), response.body());

        return mapper.readTree(response.body())
                .get("token").asText();
    }

    @Test
    void votingEdgeCases() throws Exception {

        String unique = UUID.randomUUID()
                .toString().replace("-", "");

        String managerEmail = "vote-manager-" + unique + "@test.com";
        String studentEmail = "vote-student-" + unique + "@test.com";
        String password = "VotingTest@123";

        // 1. Register manager and student.

        register("Voting Manager", managerEmail, password);
        register("Voting Student", studentEmail, password);

        // 2. Promote manager.

        int updated = jdbcTemplate.update(
                "UPDATE users SET role = 'MANAGER' WHERE email = ?",
                managerEmail
        );

        assertEquals(1, updated);

        // 3. Login.

        String managerToken = login(managerEmail, password);
        String studentToken = login(studentEmail, password);

        // 4. Create meal.

        LocalDate mealDate = LocalDate.now().plusDays(15);
        LocalDateTime deadline = mealDate.minusDays(1).atTime(8, 0);

        String mealBody = """
                {
                    "title": "Voting Edge Test",
                    "description": "Testing voting restrictions",
                    "mealDate": "%s",
                    "mealType": "DINNER",
                    "votingDeadline": "%s"
                }
                """.formatted(mealDate, deadline);

        HttpResponse<String> mealResponse = send(
                "POST", "/api/meals", mealBody, managerToken
        );

        assertEquals(201, mealResponse.statusCode(), mealResponse.body());

        long mealId = mapper.readTree(mealResponse.body())
                .get("id").asLong();

        String votePath = "/api/meals/" + mealId + "/votes";

        // 5. Student casts YES vote.

        HttpResponse<String> firstVote = send(
                "POST", votePath, """
                {"vote":"YES"}
                """, studentToken
        );

        assertEquals(200, firstVote.statusCode(), firstVote.body());

        // 6. Same student changes YES to NO.

        HttpResponse<String> changedVote = send(
                "POST", votePath, """
                {"vote":"NO"}
                """, studentToken
        );

        assertEquals(200, changedVote.statusCode(), changedVote.body());

        // 7. Verify only one vote record exists.

        Long voteCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM meal_votes WHERE meal_id = ?",
                Long.class,
                mealId
        );

        assertEquals(1L, voteCount);

        // 8. Verify the current vote is NO.

        HttpResponse<String> myVote = send(
                "GET",
                "/api/meals/" + mealId + "/votes/me",
                null,
                studentToken
        );

        assertEquals(200, myVote.statusCode(), myVote.body());

        JsonNode voteJson = mapper.readTree(myVote.body());

        assertEquals("NO", voteJson.get("vote").asText());

        // 9. Manager cannot cast a student vote.

        HttpResponse<String> managerVote = send(
                "POST", votePath, """
                {"vote":"YES"}
                """, managerToken
        );

        assertEquals(403, managerVote.statusCode());

        // 10. Move deadline into the past.

        jdbcTemplate.update(
                "UPDATE meals SET voting_deadline = ? WHERE id = ?",
                LocalDateTime.now().minusMinutes(5),
                mealId
        );

        HttpResponse<String> afterDeadline = send(
                "POST", votePath, """
                {"vote":"YES"}
                """, studentToken
        );

        assertEquals(400, afterDeadline.statusCode());

        // 11. Restore future deadline and close the meal.

        jdbcTemplate.update(
                "UPDATE meals SET voting_deadline = ?, status = 'CLOSED' WHERE id = ?",
                LocalDateTime.now().plusHours(2),
                mealId
        );

        HttpResponse<String> closedMealVote = send(
                "POST", votePath, """
                {"vote":"YES"}
                """, studentToken
        );

        assertEquals(400, closedMealVote.statusCode());

        // 12. Cancelled meal must also reject voting.
        // Reopen only for this test, then use the actual cancellation API.

        jdbcTemplate.update(
                "UPDATE meals SET status = 'OPEN' WHERE id = ?",
                mealId
        );

        HttpResponse<String> cancelResponse = send(
                "PATCH",
                "/api/meals/" + mealId + "/cancel",
                null,
                managerToken
        );

        assertEquals(200, cancelResponse.statusCode(), cancelResponse.body());

        HttpResponse<String> cancelledMealVote = send(
                "POST", votePath, """
                {"vote":"YES"}
                """, studentToken
        );

        assertEquals(400, cancelledMealVote.statusCode());
    }
}
