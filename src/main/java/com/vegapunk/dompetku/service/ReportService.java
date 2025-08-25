package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.BudgetStatusDTO;
import com.vegapunk.dompetku.model.response.BudgetStatusResponse;
import com.vegapunk.dompetku.model.response.CategoryExpenseDTO;
import com.vegapunk.dompetku.model.response.SpendingBudgetDTO;
import com.vegapunk.dompetku.model.response.SummaryResponse;
import com.vegapunk.dompetku.repository.BudgetRepository;
import com.vegapunk.dompetku.repository.CategoryRepository;
import com.vegapunk.dompetku.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    public ApiResponse<SummaryResponse> getSummary(User user, Integer year, Integer month) {
        var startDate = YearMonth.of(year, month).atDay(1);
        var endDate = YearMonth.of(year, month).atEndOfMonth();

        var totalIncome = transactionRepository.getTotalIncome(user, startDate, endDate);
        var totalExpense = transactionRepository.getTotalExpense(user, startDate, endDate);
        List<CategoryExpenseDTO> expenseByCategory = transactionRepository.getExpenseByCategory(user, startDate, endDate);

        return ApiResponse.<SummaryResponse>builder()
            .message("Success getting summary")
            .data(SummaryResponse.builder()
                .startDate(startDate)
                .netIncome(totalIncome.subtract(totalExpense))
                .endDate(endDate)
                .expenseByCategory(expenseByCategory)
                .totalExpense(totalExpense)
                .totalIncome(totalIncome)
                .build())
            .build();
    }

    public ApiResponse<List<BudgetStatusResponse>> getBudgetStatus(User user, Integer year, Integer month) {
        var budgets = budgetRepository.findByUsersAndPeriodYearAndPeriodMonth(user, year, month);
        var categories = categoryRepository.findAllByUsers(user);

        var startDate = YearMonth.of(year, month).atDay(1);
        var endDate = YearMonth.of(year, month).atEndOfMonth();

        var totalSpent = transactionRepository.getTotalSpentByCategory(user, startDate, endDate);

        var budgetMap = budgets.stream()
            .collect(Collectors.toMap(
                BudgetStatusDTO::getCategoryName,
                BudgetStatusDTO::getBudgetAmount
            ));

        var spendingMap = totalSpent.stream()
            .collect(Collectors.toMap(
                SpendingBudgetDTO::getCategoryName,
                SpendingBudgetDTO::getSpendingAmount
            ));

        var data = categories.stream()
            .map(category -> buildBudgetStatusResponse(category, budgetMap, spendingMap))
            .toList();

        return ApiResponse.<List<BudgetStatusResponse>>builder()
            .message("Success getting budget status")
            .data(data)
            .build();
    }

    private BudgetStatusResponse buildBudgetStatusResponse(Category category, Map<String, BigDecimal> budgetMap, Map<String, BigDecimal> spendingMap) {
        var budgetedAmount = budgetMap.getOrDefault(category.getName(), BigDecimal.ZERO);
        var spendingAmount = spendingMap.getOrDefault(category.getName(), BigDecimal.ZERO);
        var remainingAmount = budgetedAmount.subtract(spendingAmount);

        var spendingPercentage = budgetedAmount.compareTo(BigDecimal.ZERO) > 0 ?
            spendingAmount.multiply(BigDecimal.valueOf(100)).divide(budgetedAmount, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        return BudgetStatusResponse.builder()
            .budgetId(category.getId())
            .categoryId(category.getId())
            .categoryName(category.getName())
            .totalSpent(spendingAmount)
            .budgetAmount(budgetedAmount)
            .remainingAmount(remainingAmount)
            .spendingPercentage(spendingPercentage)
            .build();
    }
}
