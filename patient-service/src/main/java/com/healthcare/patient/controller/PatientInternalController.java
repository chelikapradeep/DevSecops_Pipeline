package com.healthcare.patient.controller;

import com.healthcare.patient.dto.UserProfileResponse;
import com.healthcare.patient.service.PatientService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/users")
public class PatientInternalController {

    private final PatientService patientService;

    public PatientInternalController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/{id}")
    public UserProfileResponse getById(@PathVariable("id") Long id) {
        // internal endpoints do not enforce auth; caller identity is validated upstream
        return patientService.getProfileInternal(id);
    }

    @GetMapping(params = "email")
    public UserProfileResponse getByEmail(@RequestParam("email") String email) {
        return patientService.getProfileByEmailInternal(email);
    }
}

