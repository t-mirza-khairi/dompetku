package com.vegapunk.dompetku.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
@ConfigurationProperties(prefix = "dompetku.jwt")
public record JwtProperties(
    @NotBlank
    String secretKey,
    @Min(0)
    long jwtExpiration,
    @Min(0)
    long refreshExpiration
) {
}
