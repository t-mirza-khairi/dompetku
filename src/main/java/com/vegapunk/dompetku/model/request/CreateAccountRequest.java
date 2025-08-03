package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreateAccountRequest(
    @NotBlank
    String name,
    @NotNull
    AccountType type,
    @NotNull
    BigDecimal initialBalance
) {
}
