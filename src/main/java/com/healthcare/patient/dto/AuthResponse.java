package com.healthcare.patient.dto;

import com.healthcare.common.enums.Role;
import lombok.Builder;

@Builder
public record AuthResponse(
        String token,
        Long userId,
        String email,
        String fullName,
        Role role
) {
}
