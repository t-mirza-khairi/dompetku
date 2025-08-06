package com.vegapunk.dompetku.model.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record BudgetResponse(
    UUID id,
    UUID categoryId,
    String categoryName,
    BigDecimal amount,
    Integer year,
    Integer month
) implements Response {
}
