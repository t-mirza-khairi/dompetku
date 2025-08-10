package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Debt;
import com.vegapunk.dompetku.model.entity.Transaction;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.DebtStatus;
import com.vegapunk.dompetku.model.enums.DebtType;
import com.vegapunk.dompetku.model.enums.TransactionType;
import com.vegapunk.dompetku.model.request.CreateDebtRequest;
import com.vegapunk.dompetku.model.request.PayDebtRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.DebtResponse;
import com.vegapunk.dompetku.model.response.DeptResponse;
import com.vegapunk.dompetku.model.response.MessageResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.repository.AccountRepository;
import com.vegapunk.dompetku.repository.DebtRepository;
import com.vegapunk.dompetku.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DebtService {

    private final DebtRepository debtRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public ApiResponse<DeptResponse> createDebt(CreateDebtRequest request, User user) {

        var debt = Debt.builder()
            .type(request.type())
            .personName(request.personName())
            .status(DebtStatus.UNPAID)
            .amount(request.amount())
            .dueDate(request.dueDate())
            .users(user)
            .build();

        var savedDebt = debtRepository.save(debt);

        return ApiResponse.<DeptResponse>builder()
            .message("Successfully recorded the debt")
            .data(DeptResponse.builder()
                .id(savedDebt.getId())
                .personName(savedDebt.getPersonName())
                .amount(savedDebt.getAmount())
                .type(savedDebt.getType())
                .status(savedDebt.getStatus())
                .dueDate(savedDebt.getDueDate())
                .createdAt(savedDebt.getCreatedAt())
                .build())
            .errors(null)
            .build();
    }

    @Transactional
    public ApiResponse<MessageResponse> payDebt(UUID id, PayDebtRequest request, User user) {
        var debt = debtRepository.findByIdAndUsers(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.DEBT_NOT_FOUND));

        //TODO
        // Misalkan hutang sudah bayar throw exception
        if(debt.getStatus() == DebtStatus.PAID) {
            throw new ApiException(ErrorCode.DEBT_BEEN_PAID);
        }

        var account = accountRepository.findByIdAndUsersAndDeletedAtIsNull(request.accountId(), user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        var transactionType = debt.getType() == DebtType.DEBT ? TransactionType.EXPENSE : TransactionType.INCOME;

        switch (transactionType) {
            case INCOME:
                account.setBalance(account.getBalance().add(debt.getAmount()));
                break;
            case EXPENSE:
                if(account.getBalance().compareTo(debt.getAmount()) < 0) {
                    throw new ApiException(ErrorCode.INSUFFICIENT_FUNDS);
                }
                account.setBalance(account.getBalance().subtract(debt.getAmount()));
                break;
        }
        debt.setStatus(DebtStatus.PAID);
        accountRepository.save(account);

        var transaction = Transaction.builder()
            .accounts(account)
            .type(transactionType)
            .amount(debt.getAmount())
            .description(String.format("Paid debt of %s", debt.getAmount()))
            .transactionDate(Instant.now())
            .build();
        transactionRepository.save(transaction);

        return ApiResponse.<MessageResponse>builder()
            .message("Successfully paid the debt")
            .data(MessageResponse.builder()
                .message("Successfully paid the debt")
                .build())
            .build();
    }

    public PagedResponse<DebtResponse> getAllDebts(Pageable pageable, User user) {
        var debts = debtRepository.findAllByUsers(pageable, user);

        var content = debts.stream()
            .map(debt -> DebtResponse.builder()
                .id(debt.getId())
                .personName(debt.getPersonName())
                .type(debt.getType())
                .amount(debt.getAmount())
                .status(debt.getStatus())
                .dueDate(debt.getDueDate())
                .createdAt(debt.getCreatedAt())
                .build()
            ).toList();

        return PagedResponse.<DebtResponse>builder()
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .last(debts.isLast())
            .totalPages(debts.getTotalPages())
            .totalElements(debts.getTotalElements())
            .content(content)
            .build();
    }
}
