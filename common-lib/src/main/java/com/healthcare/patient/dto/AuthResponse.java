package com.healthcare.patient.dto;

import com.healthcare.common.enums.Role;

public record AuthResponse(
        String token,
        Long userId,
        String email,
        String fullName,
        Role role
) {
}

