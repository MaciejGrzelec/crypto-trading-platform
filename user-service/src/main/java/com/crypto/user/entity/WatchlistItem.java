package com.crypto.user.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "watchlist_items",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "asset_id"}
        )
)
public class WatchlistItem {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @Column(name = "asset_id", nullable = false, length = 100)
    private String assetId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}