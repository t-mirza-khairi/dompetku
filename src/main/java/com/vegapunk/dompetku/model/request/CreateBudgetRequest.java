package com.vegapunk.dompetku.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record CreateBudgetRequest(
    @NotNull
    UUID categoryId,
    @NotNull
    BigDecimal amount,
    @NotNull
    Integer year,
    @NotNull
    Integer month
) implements Request {
}
