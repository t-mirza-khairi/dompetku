package com.vegapunk.dompetku.model.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Builder
public record SummaryResponse(
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal totalIncome,
    BigDecimal totalExpense,
    BigDecimal netIncome,
    List<CategoryExpenseDTO> expenseByCategory
) implements Response {
}
