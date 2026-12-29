package com.crypto.user.dto;

import java.time.Instant;

public record WatchlistItemResponse(
        String assetId,
        Instant createdAt
) {
}