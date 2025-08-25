package com.vegapunk.dompetku.model.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record BudgetStatusResponse(
    UUID budgetId,
    UUID categoryId,
    String categoryName,
    BigDecimal budgetAmount,
    BigDecimal totalSpent,
    BigDecimal remainingAmount,
    BigDecimal spendingPercentage
) {
}
