package com.erick.pet_walking_api.dto.response;

public record RefreshResponse(
        String token,
        String tokenType, // siempre "Bearer"
        long expiresIn // segundos
) {
}
