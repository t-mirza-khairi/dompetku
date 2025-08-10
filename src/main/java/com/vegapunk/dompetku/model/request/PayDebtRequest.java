package com.vegapunk.dompetku.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record PayDebtRequest(
    @NotNull
    UUID accountId
) implements Request {
}
