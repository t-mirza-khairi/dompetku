package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.enums.DebtStatus;
import com.vegapunk.dompetku.model.enums.DebtType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record DeptResponse(
    UUID id,
    DebtType type,
    String personName,
    BigDecimal amount,
    Instant dueDate,
    DebtStatus status,
    ZonedDateTime createdAt
) implements Response{
}
