package com.hmap.backend.auth.service;

import com.auth0.jwt.JWT;
import com.hmap.backend.auth.entity.Auth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withUserConfiguration(TokenService.class);

    @ParameterizedTest
    @ValueSource(strings = {"", "short-fixture"})
    void startupRejectsAnEmptyOrShortSigningKey(String key) {
        context.withPropertyValues("api.security.token.secret=" + key).run(result ->
                assertThat(result.getStartupFailure())
                        .hasRootCauseInstanceOf(IllegalArgumentException.class)
                        .hasRootCauseMessage(
                                "JWT_SECRET debe contener al menos 32 bytes y no debe tener espacios al inicio ni al final"));
    }

    @Test
    @ResourceLock(Resources.TIME_ZONE)
    void tokenExpiresAfterTwoHoursWhenJvmRunsInUtc() {
        var previousZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            var key = new byte[32];
            new SecureRandom().nextBytes(key);
            var service = new TokenService(Base64.getEncoder().encodeToString(key));
            var user = Auth.builder().email("guest@example.invalid").build();

            var earliest = Instant.now().plus(Duration.ofHours(2)).truncatedTo(ChronoUnit.SECONDS);
            var token = service.generateToken(user);
            var latest = Instant.now().plus(Duration.ofHours(2)).truncatedTo(ChronoUnit.SECONDS);

            assertThat(JWT.decode(token).getExpiresAtAsInstant()).isBetween(earliest, latest);
            assertThat(service.getSubject(token)).isEqualTo(user.getEmail());
        } finally {
            TimeZone.setDefault(previousZone);
        }
    }
}
