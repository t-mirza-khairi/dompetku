package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.TransactionType;
import com.vegapunk.dompetku.model.response.TransactionResponse;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record UpdateTransactionRequest(
    UUID accountId,
    UUID categoryId,
    BigDecimal amount,
    TransactionType type,
    LocalDate transactionDate,
    String description
) implements Request {
}
