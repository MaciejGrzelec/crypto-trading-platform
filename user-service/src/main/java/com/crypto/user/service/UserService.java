package com.crypto.user.service;

import com.crypto.user.dto.UpdatePreferencesRequest;
import com.crypto.user.dto.UserProfileResponse;
import com.crypto.user.dto.WatchlistItemResponse;
import com.crypto.user.entity.UserProfile;
import com.crypto.user.exception.ProfileNotFoundException;
import com.crypto.user.mapper.UserMapper;
import com.crypto.user.repository.UserRepository;
import com.crypto.user.repository.WatchlistRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final WatchlistRepository watchlistRepository;

    private final UserMapper userMapper;

    public UserService(
            UserRepository userRepository,
            WatchlistRepository watchlistRepository,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.watchlistRepository = watchlistRepository;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserProfileResponse initializeProfile(Jwt jwt) {

        String subject = requireSubject(jwt);

        userRepository.insertIfAbsent(
                UUID.randomUUID(),
                subject,
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email")
        );

        UserProfile user = findUser(subject);

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(Jwt jwt) {

        UserProfile user = findUser(requireSubject(jwt));

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserProfileResponse updatePreferences(
            Jwt jwt,
            UpdatePreferencesRequest request
    ) {

        UserProfile user = findUser(requireSubject(jwt));

        user.updatePreferences(
                request.preferredCurrency(),
                request.emailNotificationsEnabled()
        );

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<WatchlistItemResponse> getWatchlist(Jwt jwt) {

        UserProfile user = findUser(requireSubject(jwt));

        return watchlistRepository
                .findAllByUser_IdOrderByAssetIdAsc(user.getId())
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public void addToWatchlist(
            Jwt jwt,
            String assetId
    ) {

        UserProfile user = findUser(requireSubject(jwt));

        watchlistRepository.insertIfAbsent(
                UUID.randomUUID(),
                user.getId(),
                assetId
        );
    }

    @Transactional
    public void removeFromWatchlist(
            Jwt jwt,
            String assetId
    ) {

        UserProfile user = findUser(requireSubject(jwt));

        watchlistRepository.deleteItem(
                user.getId(),
                assetId
        );
    }

    private UserProfile findUser(String subject) {

        return userRepository
                .findByKeycloakSubject(subject)
                .orElseThrow(ProfileNotFoundException::new);
    }

    private String requireSubject(Jwt jwt) {

        String subject = jwt.getSubject();

        if (subject == null || subject.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Missing subject claim"
            );
        }

        return subject;
    }
}