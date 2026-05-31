package com.healthcare.patient.dto;

public record LoginRequest(
        String email,
        String password
) {
}

