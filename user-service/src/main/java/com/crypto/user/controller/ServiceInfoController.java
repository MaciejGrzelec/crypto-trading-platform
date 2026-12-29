package com.crypto.user.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class ServiceInfoController {

    private final String port;

    public ServiceInfoController(@Value("${server.port}") String port) {
        this.port = port;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public UserResponse getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return new UserResponse(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email")
        );
    }

    @GetMapping("/admin/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> getAdminStatus() {
        return Map.of("message", "Admin access granted");
    }

    @GetMapping("/status")
    public ServiceStatusResponse getStatus() {

        return new ServiceStatusResponse(
                "user-service",
                "RUNNING",
                port
        );
    }

    public record UserResponse(
            String id,
            String username,
            String email
    ) {
    }

    public record ServiceStatusResponse(
            String service,
            String status,
            String port) {
    }
}