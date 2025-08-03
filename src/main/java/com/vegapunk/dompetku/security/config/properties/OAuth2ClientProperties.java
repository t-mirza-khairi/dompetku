package com.vegapunk.dompetku.security.config.properties;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
@ConfigurationProperties(prefix = "dompetku.oauth2")
public record OAuth2ClientProperties(
    @NotBlank
    String frontendRedirectUrl,
    @NotBlank
    String frontendErrorUrl
) {
}
