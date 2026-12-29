package com.crypto.user.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakRoleConverterTest {

    private final KeycloakRoleConverter converter =
            new KeycloakRoleConverter();

    @Test
    void shouldConvertKeycloakRolesToAuthorities() {

        // given
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("test-user")
                .claim("realm_access", Map.of(
                        "roles", List.of("USER", "ADMIN")
                ))
                .build();

        // when
        var authorities = converter.convert(jwt);

        // then
        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(
                        "ROLE_USER",
                        "ROLE_ADMIN"
                );
    }

    @Test
    void shouldHandleMissingRealmAccess() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("test-user")
                .build();

        var authorities = converter.convert(jwt);

        assertThat(authorities).isEmpty();
    }

    @Test
    void shouldPreserveScopeAuthorities() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("test-user")
                .claim("scope", "openid profile")
                .claim("realm_access", Map.of(
                        "roles", List.of("USER")
                ))
                .build();

        var authorities = converter.convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(
                        "SCOPE_openid",
                        "SCOPE_profile",
                        "ROLE_USER"
                );
    }
}