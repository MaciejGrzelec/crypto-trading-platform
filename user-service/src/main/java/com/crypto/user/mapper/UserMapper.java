package com.crypto.user.mapper;

import com.crypto.user.dto.UserProfileResponse;
import com.crypto.user.dto.WatchlistItemResponse;
import com.crypto.user.entity.UserProfile;
import com.crypto.user.entity.WatchlistItem;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserMapper {

    UserProfileResponse toResponse(UserProfile user);

    WatchlistItemResponse toResponse(WatchlistItem item);
}