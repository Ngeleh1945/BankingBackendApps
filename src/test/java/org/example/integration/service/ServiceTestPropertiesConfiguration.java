package org.example.integration.service;

import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@Configuration
public class ServiceTestPropertiesConfiguration {

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("antideo.api.base-url", () -> "https://api.antideo.com");
    registry.add("antideo.api.key", () -> "test-key");
    registry.add("jwt.secret", () -> "test-secret-key-that-is-at-least-32-bytes-long-for-hs256");
    registry.add("app.security.cookie.secure", () -> "false");
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    registry.add("spring.jpa.properties.hibernate.halt_on_error", () -> "false");
  }
}