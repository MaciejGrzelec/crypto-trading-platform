CREATE TABLE watchlist_items
(

    id         UUID PRIMARY KEY,

    user_id    UUID         NOT NULL,

    asset_id   VARCHAR(100) NOT NULL,

    created_at TIMESTAMPTZ
                            NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_watchlist_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE,

    CONSTRAINT uq_watchlist_user_asset
        UNIQUE (user_id, asset_id)
);