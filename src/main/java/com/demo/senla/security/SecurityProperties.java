package com.demo.senla.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("app.security")
public record SecurityProperties(
        @NotBlank String adminPassword,
        @NotBlank String jwtSecret,
        @NotNull @DurationMin(seconds = 1, message = "JWT_TTL must be >= 1 second") Duration tokenTtl
) {
}
