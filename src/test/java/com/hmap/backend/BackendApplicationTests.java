package com.hmap.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @DynamicPropertySource
    static void isolatedConfiguration(DynamicPropertyRegistry properties) {
        var database = "jdbc:h2:mem:hmap_" + UUID.randomUUID() + ";MODE=PostgreSQL";
        var key = new byte[32];
        new SecureRandom().nextBytes(key);
        var signingKey = Base64.getEncoder().encodeToString(key);

        properties.add("spring.datasource.url", () -> database);
        properties.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        properties.add("spring.datasource.username", () -> "sa");
        properties.add("spring.datasource.password", () -> "");
        properties.add("spring.flyway.enabled", () -> false);
        properties.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        properties.add("api.security.token.secret", () -> signingKey);
    }

    @Test
    void contextLoads() {
    }
}
