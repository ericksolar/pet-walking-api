package com.erick.pet_walking_api.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erick.pet_walking_api.dto.request.LoginRequest;
import com.erick.pet_walking_api.dto.response.LoginResponse;
import com.erick.pet_walking_api.dto.response.RefreshResponse;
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
    private final RefreshTokenService refreshTokenService;

    @Transactional // guarda el refresh token
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .filter(u -> !u.isDeleted())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));

        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds(),
                refreshTokenService.create(user), refreshTokenService.getExpirationSeconds());
    }

    // Token de acceso nuevo, con los roles actuales del usuario
    @Transactional(readOnly = true)
    public RefreshResponse refresh(String refreshToken) {
        User user = refreshTokenService.getUserOrThrow(refreshToken);
        return new RefreshResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds());
    }

    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }
}
