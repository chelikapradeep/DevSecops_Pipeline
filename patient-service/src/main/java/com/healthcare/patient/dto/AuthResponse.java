package com.healthcare.patient.dto;

import com.healthcare.common.enums.Role;

import java.time.Instant;

public record AuthResponse(
        String token,
        Long userId,
        String email,
        String fullName,
        Role role,
        Instant createdAt
) {
}

