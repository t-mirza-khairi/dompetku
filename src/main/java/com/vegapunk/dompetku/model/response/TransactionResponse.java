package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.enums.TransactionType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;

@Builder
public record TransactionResponse(
    UUID id,
    UUID accountId,
    String accountName,
    UUID categoryId,
    String categoryName,
    TransactionType type,
    BigDecimal amount,
    String description,
    LocalDate transactionDate,
    ZonedDateTime createdAt
) implements Response {
}
