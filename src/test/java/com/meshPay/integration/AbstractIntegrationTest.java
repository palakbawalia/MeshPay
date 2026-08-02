package com.meshPay.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
public abstract class AbstractIntegrationTest {

    // Points at the manually-run Docker containers
    // (meshpay-postgres, meshpay-redis) rather than Testcontainers-managed
    // ones, due to a Windows/Docker Desktop named-pipe detection issue.
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:postgresql://localhost:5432/meshpay");
        registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("TEST_DB_USER", "meshpay_user"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("TEST_DB_PASSWORD", "devpassword123"));

        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> 6379);
    }
}