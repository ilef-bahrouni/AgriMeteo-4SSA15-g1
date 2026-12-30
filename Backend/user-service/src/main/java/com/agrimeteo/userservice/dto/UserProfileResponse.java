package com.agrimeteo.userservice.dto;

import com.agrimeteo.userservice.domain.UserProfile;

import java.time.Instant;

public record UserProfileResponse(Long id, String username, String email, String fullName, String phone,
                                  String region, boolean active, Instant createdAt) {

    public static UserProfileResponse from(UserProfile u) {
        return new UserProfileResponse(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getPhone(),
                u.getRegion(), u.isActive(), u.getCreatedAt());
    }
}
