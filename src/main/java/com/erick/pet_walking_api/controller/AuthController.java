package com.erick.pet_walking_api.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.erick.pet_walking_api.dto.request.LoginRequest;
import com.erick.pet_walking_api.dto.response.LoginResponse;
import com.erick.pet_walking_api.dto.response.UserResponse;
import com.erick.pet_walking_api.service.AuthService;
import com.erick.pet_walking_api.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    // Público (ver SecurityConfig): email + contraseña → token
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName()); // el "sub" del token
        return userService.findById(userId);
    }
}
