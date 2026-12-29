package com.crypto.user.dto;

import com.crypto.user.model.Currency;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        Currency preferredCurrency,
        boolean emailNotificationsEnabled,
        Instant createdAt
) {
}