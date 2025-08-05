package com.vegapunk.dompetku.model.request;

import com.vegapunk.dompetku.model.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CreateCategoryRequest(
    @NotBlank
    String name,
    @NotNull
    CategoryType type
) implements Request {
}
