package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.DebtType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record CreateDebtRequest(
    @NotNull
    DebtType type,
    @NotBlank
    String personName,
    @NotNull
    BigDecimal amount,
    @NotNull
    Instant dueDate
) implements Request {
}
