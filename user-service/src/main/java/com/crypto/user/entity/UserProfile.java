package com.crypto.user.entity;

import com.crypto.user.model.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users")
public class UserProfile {

    @Id
    private UUID id;

    @Column(name = "keycloak_subject", nullable = false, unique = true)
    private String keycloakSubject;

    private String username;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_currency", nullable = false, length = 3)
    private Currency preferredCurrency;

    @Column(name = "email_notifications_enabled", nullable = false)
    private boolean emailNotificationsEnabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void updatePreferences(Currency currency, boolean emailNotificationsEnabled) {
        this.preferredCurrency = currency;
        this.emailNotificationsEnabled = emailNotificationsEnabled;
    }
}
