package com.vegapunk.dompetku.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
public record TransferRequest(
    @NotNull
    UUID fromAccountId,
    @NotNull
    UUID toAccountId,
    @NotNull
    BigDecimal amount,
    @NotNull
    Instant transactionDate,
    String description
) implements Request {
}
