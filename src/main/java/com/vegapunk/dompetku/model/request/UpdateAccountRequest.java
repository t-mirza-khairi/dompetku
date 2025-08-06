package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.response.Response;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record UpdateAccountRequest(
    @NotBlank
    String name
) implements Response {
}
