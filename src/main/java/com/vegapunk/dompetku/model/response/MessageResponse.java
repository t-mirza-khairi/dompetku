package com.vegapunk.dompetku.model.response;

import lombok.Builder;

@Builder
public record MessageResponse(
    String message
) implements Response {
}
