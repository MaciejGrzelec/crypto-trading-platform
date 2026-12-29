package com.crypto.user.controller;

import com.crypto.user.dto.UpdatePreferencesRequest;
import com.crypto.user.dto.UserProfileResponse;
import com.crypto.user.dto.WatchlistItemResponse;
import com.crypto.user.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/me")
    public UserProfileResponse initializeProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return userService.initializeProfile(jwt);
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return userService.getCurrentUser(jwt);
    }

    @PutMapping("/me/preferences")
    public UserProfileResponse updatePreferences(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdatePreferencesRequest request
    ) {
        return userService.updatePreferences(jwt, request);
    }

    @GetMapping("/me/watchlist")
    public List<WatchlistItemResponse> getWatchlist(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return userService.getWatchlist(jwt);
    }

    @PutMapping("/me/watchlist/{assetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToWatchlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable
            @Pattern(regexp = "[a-z0-9][a-z0-9-]{0,99}")
            String assetId
    ) {
        userService.addToWatchlist(jwt, assetId);
    }

    @DeleteMapping("/me/watchlist/{assetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWatchlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable
            @Pattern(regexp = "[a-z0-9][a-z0-9-]{0,99}")
            String assetId
    ) {
        userService.removeFromWatchlist(jwt, assetId);
    }

    @GetMapping("/admin/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> getAdminStatus() {

        return Map.of(
                "message", "Admin access granted"
        );
    }
}