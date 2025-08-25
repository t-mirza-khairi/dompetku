package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record CreateTransactionRequest(
    @NotNull
    UUID accountId,
    @NotNull
    UUID categoryId,
    @NotNull
    BigDecimal amount,
    @NotNull
    TransactionType type,
    @NotNull
    LocalDate transactionDate,
    String description
) implements Request {
}
