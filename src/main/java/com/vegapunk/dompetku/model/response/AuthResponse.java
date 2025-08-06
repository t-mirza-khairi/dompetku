package com.vegapunk.dompetku.model.response;

import lombok.Builder;

@Builder
public record AuthResponse(
    String accessToken,
    String refreshToken
) implements Response {
}