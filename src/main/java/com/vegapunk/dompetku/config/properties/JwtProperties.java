package com.vegapunk.dompetku.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
    @Min(0)
    Duration expiration,
    @Min(0)
    Duration refreshTokenExpiration
) {
}
