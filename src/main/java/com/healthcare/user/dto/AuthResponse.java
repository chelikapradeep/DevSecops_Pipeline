package com.healthcare.user.dto;

import com.healthcare.user.Role;

public record AuthResponse(String token, Long userId, String email, String fullName, Role role) {
}
