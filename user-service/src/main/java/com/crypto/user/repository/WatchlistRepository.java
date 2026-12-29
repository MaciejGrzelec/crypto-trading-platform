package com.crypto.user.repository;

import com.crypto.user.entity.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, UUID> {

    List<WatchlistItem> findAllByUser_IdOrderByAssetIdAsc(UUID userId);

    @Modifying
    @Query(value = """
            INSERT INTO watchlist_items (
                id,
                user_id,
                asset_id
            )
            VALUES (
                :id,
                :userId,
                :assetId
            )
            ON CONFLICT (user_id, asset_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID id,
            @Param("userId") UUID userId,
            @Param("assetId") String assetId
    );

    @Modifying
    @Query(value = """
            DELETE FROM watchlist_items
            WHERE user_id = :userId
              AND asset_id = :assetId
            """, nativeQuery = true)
    int deleteItem(
            @Param("userId") UUID userId,
            @Param("assetId") String assetId
    );
}