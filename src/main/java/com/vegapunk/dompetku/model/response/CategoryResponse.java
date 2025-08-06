package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.enums.CategoryType;
import lombok.Builder;

import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record CategoryResponse(
    UUID id,
    String name,
    CategoryType type,
    ZonedDateTime createdAt
) implements Response {
}
