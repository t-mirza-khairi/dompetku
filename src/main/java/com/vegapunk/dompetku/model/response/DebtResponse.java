package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.enums.DebtStatus;
import com.vegapunk.dompetku.model.enums.DebtType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record DebtResponse(
    UUID id,
    DebtType type,
    String personName,
    BigDecimal amount,
    DebtStatus status,
    Instant dueDate,
    ZonedDateTime createdAt
) implements Response {
}
