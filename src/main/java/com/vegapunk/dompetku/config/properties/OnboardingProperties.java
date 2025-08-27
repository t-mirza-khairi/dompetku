package com.vegapunk.dompetku.config.properties;

import com.vegapunk.dompetku.model.enums.AccountType;
import com.vegapunk.dompetku.model.enums.CategoryType;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

@ConfigurationProperties(prefix = "default")
public record OnboardingProperties(
    List<DefaultAccounts> accounts,
    List<DefaultCategories> categories
) {
    public record DefaultAccounts(
        String name,
        AccountType type,
        BigDecimal balance
    ){}

    public record DefaultCategories(String name, CategoryType type){}
}
