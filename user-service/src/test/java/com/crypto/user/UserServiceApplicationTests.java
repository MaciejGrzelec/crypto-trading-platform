package com.crypto.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ActiveProfiles("test")
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.cloud.config.enabled=false",
                "eureka.client.enabled=false"
        }
)
class UserServiceApplicationTests {

    @LocalServerPort
    private int port;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    @Test
    void shouldReturnUnauthorizedWhenTokenIsMissing()
            throws Exception {

        HttpResponse<String> response =
                sendRequest("/api/users/status", null);

        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void shouldReturnUserServiceStatusWhenAuthenticated()
            throws Exception {

        // given
        mockJwt("user-token", "USER");

        // when
        HttpResponse<String> response =
                sendRequest(
                        "/api/users/status",
                        "user-token"
                );

        // then
        assertThat(response.statusCode()).isEqualTo(200);

        assertThat(response.body())
                .contains("\"service\":\"user-service\"")
                .contains("\"status\":\"RUNNING\"");
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotAdmin()
            throws Exception {

        mockJwt("user-token", "USER");

        HttpResponse<String> response =
                sendRequest(
                        "/api/users/admin/status",
                        "user-token"
                );

        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    void shouldAllowAdminAccess()
            throws Exception {

        mockJwt("admin-token", "ADMIN");

        HttpResponse<String> response =
                sendRequest(
                        "/api/users/admin/status",
                        "admin-token"
                );

        assertThat(response.statusCode()).isEqualTo(200);
    }

    private void mockJwt(String token, String role) {

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "RS256")
                .subject("test-user-id")
                .claim("preferred_username", "testuser")
                .claim("email", "user@example.com")
                .claim("realm_access", Map.of(
                        "roles", List.of(role)
                ))
                .build();

        when(jwtDecoder.decode(token)).thenReturn(jwt);
    }

    private HttpResponse<String> sendRequest(
            String path,
            String token
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(
                        "http://localhost:" + port + path
                ))
                .GET();

        if (token != null) {
            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        return httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }
}