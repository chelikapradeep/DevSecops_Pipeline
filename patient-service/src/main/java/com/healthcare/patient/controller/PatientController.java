package com.healthcare.patient.controller;

import com.healthcare.patient.dto.AuthResponse;
import com.healthcare.patient.dto.LoginRequest;
import com.healthcare.patient.dto.RegisterRequest;
import com.healthcare.patient.dto.UserProfileResponse;
import com.healthcare.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @Operation(summary = "Register a patient, doctor, or admin")
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return patientService.register(request);
    }

    @Operation(summary = "Login and receive a JWT")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return patientService.login(request);
    }

    @Operation(summary = "Get a user profile by id", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
    public UserProfileResponse profile(@PathVariable Long id, Authentication authentication) {
        return patientService.getProfile(id, authentication.getName());
    }
}

