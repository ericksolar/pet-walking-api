package com.erick.pet_walking_api.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erick.pet_walking_api.dto.request.LoginRequest;
import com.erick.pet_walking_api.dto.response.LoginResponse;
import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.repository.UserRepository;
import com.erick.pet_walking_api.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .filter(u -> !u.isDeleted())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));

        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds());
    }
}
