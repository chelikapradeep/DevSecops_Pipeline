package com.healthcare.patient.service.impl;

import com.healthcare.common.exception.DuplicateResourceException;
import com.healthcare.common.exception.InvalidCredentialsException;
import com.healthcare.common.exception.ResourceNotFoundException;
import com.healthcare.patient.dto.AuthResponse;
import com.healthcare.patient.dto.LoginRequest;
import com.healthcare.patient.dto.RegisterRequest;
import com.healthcare.patient.dto.UserProfileResponse;
import com.healthcare.patient.entity.AppUser;
import com.healthcare.patient.repository.UserRepository;
import com.healthcare.patient.service.PatientService;
import com.healthcare.security.JwtUtil;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service

public class PatientServiceImpl implements PatientService, UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public PatientServiceImpl(UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        AppUser user = AppUser.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();

        AppUser savedUser = userRepository.save(user);
        return toAuthResponse(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return toAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long id, String requesterEmail) {
        AppUser requester = findByEmailOrThrow(requesterEmail);
        AppUser requestedProfile = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

        boolean canView = requester.getRole() != null && (
                requester.getRole().name().equals("ADMIN") || requester.getId().equals(requestedProfile.getId())
        );

        if (!canView) {
            throw new AccessDeniedException("You cannot access this profile");
        }
        return toProfileResponse(requestedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfileInternal(Long id) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return toProfileResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByEmailInternal(String email) {
        AppUser user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return toProfileResponse(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = findByEmailOrThrow(username);
        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }

    private AppUser findByEmailOrThrow(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private AuthResponse toAuthResponse(AppUser user) {
        return new AuthResponse(

                jwtUtil.generateToken(user),
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }


    private UserProfileResponse toProfileResponse(AppUser user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}

