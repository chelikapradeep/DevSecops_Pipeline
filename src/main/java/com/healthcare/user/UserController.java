package com.healthcare.user;

import com.healthcare.user.dto.AuthResponse;
import com.healthcare.user.dto.LoginRequest;
import com.healthcare.user.dto.RegisterRequest;
import com.healthcare.user.dto.UserProfileResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/users/profile")
    UserProfileResponse profile(Authentication authentication) {
        return authService.profile(authentication.getName());
    }
}
