package com.erick.pet_walking_api.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erick.pet_walking_api.entity.RefreshToken;
import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration-days}")
    private long expirationDays;

    /** Crea una sesión y devuelve el token en claro: es la única vez que existe así. */
    @Transactional
    public String create(User user) {
        Instant now = Instant.now();
        refreshTokenRepository.deleteExpired(user.getId(), now); // limpieza de sesiones viejas

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepository.save(new RefreshToken(user, hash(token), now.plus(Duration.ofDays(expirationDays))));
        return token;
    }

    /** Devuelve el dueño del token, o 401 si no existe, caducó o la cuenta fue eliminada. */
    @Transactional(readOnly = true)
    public User getUserOrThrow(String token) {
        return refreshTokenRepository.findByTokenHash(hash(token))
                .filter(t -> !t.isExpired())
                .map(RefreshToken::getUser)
                .filter(u -> !u.isDeleted())
                .orElseThrow(() -> new BadCredentialsException("Sesión inválida o expirada"));
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.deleteByTokenHash(hash(token));
    }

    public long getExpirationSeconds() {
        return Duration.ofDays(expirationDays).toSeconds();
    }

    // SHA-256 basta (sin BCrypt): el token ya es aleatorio de 256 bits, no una contraseña
    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // todo JDK trae SHA-256
        }
    }
}
