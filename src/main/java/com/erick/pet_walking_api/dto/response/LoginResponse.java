package com.erick.pet_walking_api.dto.response;

public record LoginResponse(
        String token,
        String tokenType, // siempre "Bearer"
        long expiresIn, // segundos
        String refreshToken, // para POST /api/auth/refresh y /logout
        long refreshExpiresIn // segundos
) {
}
