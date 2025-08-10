package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.TransactionType;
import com.vegapunk.dompetku.model.response.TransactionResponse;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
public record UpdateTransactionRequest(
    UUID accountId,
    UUID categoryId,
    BigDecimal amount,
    TransactionType type,
    Instant transactionDate,
    String description
) implements Request {
}
