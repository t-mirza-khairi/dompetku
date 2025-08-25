package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Budget;
import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateBudgetRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.BudgetResponse;
import com.vegapunk.dompetku.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;

    @Transactional
    public ApiResponse<BudgetResponse> createBudget(CreateBudgetRequest request, User user) {
        if (budgetRepository.existsByUsersAndCategories_Id(user, request.categoryId())) {
            throw new ApiException(ErrorCode.BUDGET_ALREADY_EXISTS);
        }

        var budget = Budget.builder()
            .users(user)
            .categories(Category.builder()
                .id(request.categoryId())
                .build())
            .amount(request.amount())
            .periodMonth(request.month())
            .periodYear(request.year())
            .build();

        var savedBudget = budgetRepository.save(budget);

        return ApiResponse.<BudgetResponse>builder()
            .message("Success creating budget")
            .data(BudgetResponse.builder()
                .id(savedBudget.getId())
                .categoryId(savedBudget.getCategories().getId())
                .categoryName(savedBudget.getCategories().getName())
                .amount(savedBudget.getAmount())
                .month(savedBudget.getPeriodMonth())
                .year(savedBudget.getPeriodYear())
                .build())
            .errors(null)
            .build();
    }
}
