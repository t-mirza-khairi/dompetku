package com.vegapunk.dompetku.security.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Builder
@Validated
@ConfigurationProperties(prefix = "dompetku.jwt")
public record JwtProperties(
    @NotBlank
    String secretKey,
    @NotBlank
    String issuer,
    @NotNull
    Duration expiration,
    @NotNull
    Duration refreshTokenExpiration
) {
}
