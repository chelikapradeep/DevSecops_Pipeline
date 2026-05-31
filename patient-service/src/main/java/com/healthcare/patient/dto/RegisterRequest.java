package com.healthcare.patient.dto;

import com.healthcare.common.enums.Role;

public record RegisterRequest(
        String fullName,
        String email,
        String password,
        Role role
) {
}

