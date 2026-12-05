package com.hmap.backend.auth.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.hmap.backend.auth.entity.Auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

/**
 * Generación y verificación de tokens JWT.
 */
@Service
public class TokenService {

    private static final String ISSUER = "API HMAP";
    private static final Duration TOKEN_LIFETIME = Duration.ofHours(2);
    private static final int MINIMUM_KEY_BYTES = 32;

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public TokenService(@Value("${api.security.token.secret}") String secret) {
        if (secret.isBlank() || !secret.equals(secret.strip())
                || secret.getBytes(StandardCharsets.UTF_8).length < MINIMUM_KEY_BYTES) {
            throw new IllegalArgumentException(
                    "JWT_SECRET debe contener al menos 32 bytes y no debe tener espacios al inicio ni al final");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).build();
    }

    public String generateToken(Auth user) {
        try {
            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(user.getEmail())
                    .withExpiresAt(Instant.now().plus(TOKEN_LIFETIME))
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Error al generar el token JWT", exception);
        }
    }

    public String getSubject(String tokenJWT) {
        try {
            return verifier.verify(tokenJWT).getSubject();
        } catch (JWTVerificationException exception) {
            throw new RuntimeException("Token JWT inválido o expirado", exception);
        }
    }
}
