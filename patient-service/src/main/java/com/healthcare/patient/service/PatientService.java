package com.healthcare.patient.service;

import com.healthcare.patient.dto.AuthResponse;
import com.healthcare.patient.dto.LoginRequest;
import com.healthcare.patient.dto.RegisterRequest;
import com.healthcare.patient.dto.UserProfileResponse;

public interface PatientService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserProfileResponse getProfile(Long id, String requesterEmail);

    // internal helpers for other services
    UserProfileResponse getProfileInternal(Long id);

    UserProfileResponse getProfileByEmailInternal(String email);
}

