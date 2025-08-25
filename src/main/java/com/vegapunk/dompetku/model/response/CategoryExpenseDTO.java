package com.vegapunk.dompetku.model.response;

import com.vegapunk.dompetku.model.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CategoryExpenseDTO {
    private String categoryName;
    private BigDecimal totalAmount;
}
