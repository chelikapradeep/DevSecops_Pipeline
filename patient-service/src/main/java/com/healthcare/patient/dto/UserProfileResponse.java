package com.healthcare.patient.dto;

import com.healthcare.common.enums.Role;

import java.time.Instant;

public record UserProfileResponse(
        Long userId,
        String fullName,
        String email,
        Role role,
        Instant createdAt
) {
}

