package com.example.feedback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers
@ActiveProfiles("test")
class FeedbackIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired
    RestTestClient restClient;

    // --- helpers ---

    private Map<String, Object> register(String email, String password) {
        return restClient.post().uri("/api/auth/register")
                .body(Map.of("email", email, "password", password))
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                .returnResult()
                .getResponseBody();
    }

    private Map<String, Object> login(String email, String password) {
        return restClient.post().uri("/api/auth/login")
                .body(Map.of("email", email, "password", password))
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                .returnResult()
                .getResponseBody();
    }

    private Map<String, Object> createFeedback(String token, String title, String description) {
        return restClient.post().uri("/api/feedback")
                .header("Authorization", "Bearer " + token)
                .body(Map.of("title", title, "description", description))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                .returnResult()
                .getResponseBody();
    }

    private List<Map<String, Object>> listFeedback(String token) {
        return restClient.get().uri("/api/feedback")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .returnResult()
                .getResponseBody();
    }

    // --- tests ---

    @Test
    void shouldRegisterAndGetTokens() {
        var result = register("register@test.com", "password123");
        assertThat(result).containsKeys("token", "refreshToken", "userId", "tenantId");
        assertThat((String) result.get("token")).isNotBlank();
        assertThat((String) result.get("refreshToken")).isNotBlank();
    }

    @Test
    void shouldLoginWithRegisteredCredentials() {
        register("login@test.com", "password123");
        var result = login("login@test.com", "password123");
        assertThat(result).containsKeys("token", "refreshToken", "userId", "tenantId");
    }

    @Test
    void shouldRejectLoginWithWrongPassword() {
        register("wrongpw@test.com", "password123");
        restClient.post().uri("/api/auth/login")
                .body(Map.of("email", "wrongpw@test.com", "password", "wrong"))
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    void shouldRefreshToken() {
        var registered = register("refresh@test.com", "password123");
        var result = restClient.post().uri("/api/auth/refresh")
                .body(Map.of("refreshToken", registered.get("refreshToken")))
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                .returnResult()
                .getResponseBody();
        assertThat(result).containsKeys("token", "refreshToken", "userId", "tenantId");
        assertThat((String) result.get("token")).isNotBlank();
        assertThat((String) result.get("refreshToken")).isNotBlank();
    }

    @Test
    void shouldRejectUnauthenticatedAccess() {
        restClient.get().uri("/api/feedback")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void shouldCreateAndListFeedback() {
        var auth = register("feedback@test.com", "password123");
        var token = (String) auth.get("token");

        createFeedback(token, "Bug report", "Something is broken");
        createFeedback(token, "Feature request", "Add dark mode");

        var items = listFeedback(token);
        assertThat(items).hasSize(2);
        assertThat(items).extracting(m -> m.get("title"))
                .containsExactlyInAnyOrder("Bug report", "Feature request");
    }

    @Test
    void shouldEnforceTenantIsolation() {
        var authA = register("tenantA@test.com", "password123");
        var authB = register("tenantB@test.com", "password123");

        var tokenA = (String) authA.get("token");
        var tokenB = (String) authB.get("token");
        var tenantA = (String) authA.get("tenantId");
        var tenantB = (String) authB.get("tenantId");

        assertThat(tenantA).isNotEqualTo(tenantB);

        createFeedback(tokenA, "Tenant A feedback", "From A");
        createFeedback(tokenB, "Tenant B feedback", "From B");

        var itemsA = listFeedback(tokenA);
        assertThat(itemsA).hasSize(1);
        assertThat(itemsA.getFirst().get("title")).isEqualTo("Tenant A feedback");

        var itemsB = listFeedback(tokenB);
        assertThat(itemsB).hasSize(1);
        assertThat(itemsB.getFirst().get("title")).isEqualTo("Tenant B feedback");
    }

    @Test
    void shouldExposeHealthEndpoint() {
        restClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }
}
