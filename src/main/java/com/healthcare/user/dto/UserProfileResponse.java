package com.healthcare.user.dto;

import com.healthcare.user.Role;

public record UserProfileResponse(Long id, String fullName, String email, Role role) {
}
