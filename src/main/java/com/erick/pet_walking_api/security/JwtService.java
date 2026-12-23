package com.erick.pet_walking_api.security;

import com.erick.pet_walking_api.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder; // bean de SecurityConfig

    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    public String generateToken(User user) {
        Instant now = Instant.now();

        List<String> roles = user.getRoles().stream()
                .map(Enum::name) // OWNER, WALKER, ADMIN
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("pet-walking-api")
                .subject(user.getId().toString()) // "sub" = id → luego authentication.getName()
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(expirationMinutes)))
                .claim("email", user.getEmail())
                .claim("roles", roles)
                .build();

        // OJO: hay que decir HS256 explícitamente. Si no, el encoder busca una clave
        // RSA
        // y falla con "Failed to select a JWK signing key".
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
