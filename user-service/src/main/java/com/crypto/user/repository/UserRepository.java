package com.crypto.user.repository;

import com.crypto.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserProfile, UUID> {

    Optional<UserProfile> findByKeycloakSubject(String keycloakSubject);

    @Modifying
    @Query(value = """
            INSERT INTO users (
                id,
                keycloak_subject,
                username,
                email
            )
            VALUES (
                :id,
                :subject,
                :username,
                :email
            )
            ON CONFLICT (keycloak_subject) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID id,
            @Param("subject") String subject,
            @Param("username") String username,
            @Param("email") String email
    );
}