package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.enums.AccountType;
import com.vegapunk.dompetku.model.enums.CurrencyCode;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record AccountResponse(
    UUID id,
    String name,
    AccountType type,
    BigDecimal balance,
    CurrencyCode currencyCode,
    ZonedDateTime createdAt
) implements Response {
}
