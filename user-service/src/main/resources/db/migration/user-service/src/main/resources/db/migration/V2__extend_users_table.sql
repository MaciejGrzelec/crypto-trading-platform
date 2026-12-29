ALTER TABLE users

    ADD COLUMN keycloak_subject VARCHAR(255) NOT NULL UNIQUE,

    ADD COLUMN username VARCHAR(255),

    ADD COLUMN preferred_currency VARCHAR(3)
        NOT NULL DEFAULT 'USD',

    ADD COLUMN email_notifications_enabled BOOLEAN
        NOT NULL DEFAULT FALSE,

    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE users
    ADD CONSTRAINT chk_users_currency
        CHECK (preferred_currency IN ('USD', 'EUR', 'PLN'));

ALTER TABLE users
    ALTER COLUMN email DROP NOT NULL;

ALTER TABLE users
DROP
CONSTRAINT users_email_key;