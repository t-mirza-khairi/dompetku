package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Account;
import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.Transaction;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.TransactionType;
import com.vegapunk.dompetku.model.request.CreateTransactionRequest;
import com.vegapunk.dompetku.model.request.TransferRequest;
import com.vegapunk.dompetku.model.request.UpdateTransactionRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.model.response.TransactionResponse;
import com.vegapunk.dompetku.repository.AccountRepository;
import com.vegapunk.dompetku.repository.CategoryRepository;
import com.vegapunk.dompetku.repository.TransactionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serial;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ApiResponse<TransactionResponse> createTransaction(CreateTransactionRequest request) {
        var account = accountRepository.findById(request.accountId())
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        switch (request.type()) {
            case INCOME:
                account.setBalance(account.getBalance().add(request.amount()));
                break;
            case EXPENSE:
                if(account.getBalance().compareTo(request.amount()) < 0) {
                    throw new ApiException(ErrorCode.INSUFFICIENT_FUNDS);
                }
                account.setBalance(account.getBalance().subtract(request.amount()));
                break;
        }

        var savedAccount = accountRepository.save(account);

        var transaction = Transaction.builder()
            .accounts(Account.builder()
                .id(request.accountId())
                .build())
            .categories(Category.builder()
                .id(request.categoryId())
                .build())
            .amount(request.amount())
            .type(request.type())
            .transactionDate(request.transactionDate())
            .description(request.description())
            .build();

        var savedTransaction = transactionRepository.save(transaction);

        return ApiResponse.<TransactionResponse>builder()
            .message("Success creating transaction")
            .data(TransactionResponse.builder()
                .id(savedTransaction.getId())
                .accountId(savedAccount.getId())
                .categoryName(savedTransaction.getCategories().getName())
                .categoryId(savedTransaction.getCategories().getId())
                .amount(savedTransaction.getAmount())
                .type(savedTransaction.getType())
                .createdAt(savedTransaction.getCreatedAt())
                .description(savedTransaction.getDescription())
                .build())
            .errors(null)
            .build();
    }

    @Transactional
    public ApiResponse transfer(TransferRequest request, User user) {
        var fromAccount = accountRepository.findByIdAndUsers(request.fromAccountId(), user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        var toAccount = accountRepository.findByIdAndUsers(request.toAccountId(), user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        var amount = request.amount();

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new ApiException(ErrorCode.INSUFFICIENT_FUNDS);
        }

        if(request.fromAccountId().equals(request.toAccountId())) {
            throw new ApiException(ErrorCode.INVALID_TRANSFER_SELF);
        }

        var decrease = fromAccount.getBalance().subtract(amount);
        var increase = toAccount.getBalance().add(amount);

        fromAccount.setBalance(decrease);
        toAccount.setBalance(increase);

        accountRepository.saveAll(List.of(fromAccount, toAccount));

        var fromTransaction = Transaction.builder()
            .accounts(fromAccount)
            .amount(fromAccount.getBalance())
            .transactionDate(request.transactionDate())
            .type(TransactionType.TRANSFER)
            .description(request.description())
            .build();

        var toTransaction = Transaction.builder()
            .accounts(toAccount)
            .amount(toAccount.getBalance())
            .transactionDate(request.transactionDate())
            .type(TransactionType.TRANSFER)
            .description(request.description())
            .build();

        transactionRepository.saveAll(List.of(fromTransaction, toTransaction));

        return ApiResponse.builder()
            .message("Success transferring funds")
            .data(String.format("Successfully transferred %s from account %s to account %s", amount, fromAccount.getId(), toAccount.getId()))
            .errors(null)
            .build();
    }

    public PagedResponse<TransactionResponse> getAllTransactions(Pageable pageable, User user) {
        var transactions = transactionRepository.findByAccounts_Users_Id(user.getId(), pageable);

        var content = transactions.stream()
            .map(transaction -> TransactionResponse.builder()
                .id(transaction.getId())
                .accountId(transaction.getAccounts().getId())
                .accountName(transaction.getAccounts().getName())
                .categoryId(transaction.getCategories().getId())
                .categoryName(transaction.getCategories().getName())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .transactionDate(transaction.getTransactionDate())
                .createdAt(transaction.getCreatedAt())
                .build()).toList();

        return PagedResponse.<TransactionResponse>builder()
            .page(pageable.getPageNumber())
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(transactions.getTotalElements())
            .totalPages(transactions.getTotalPages())
            .last(transactions.isLast())
            .build();
    }

    public ApiResponse<TransactionResponse> getTransactionById(UUID id, User user) {
        var transaction = transactionRepository.findByIdAndAccounts_Users_Id(id, user.getId())
            .orElseThrow(() -> new ApiException(ErrorCode.TRANSACTION_NOT_FOUND));

        return ApiResponse.<TransactionResponse>builder()
            .message(String.format("Transaction with id %s found", id))
            .data(TransactionResponse.builder()
                .id(transaction.getId())
                .accountId(transaction.getAccounts().getId())
                .accountName(transaction.getAccounts().getName())
                .categoryId(transaction.getCategories().getId())
                .categoryName(transaction.getCategories().getName())
                .transactionDate(transaction.getTransactionDate())
                .type(transaction.getType())
                .createdAt(transaction.getCreatedAt())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .build())
            .build();
    }

    @Transactional
    public ApiResponse<TransactionResponse> updateTransaction(UUID id, UpdateTransactionRequest request, User user) {
        var transaction = transactionRepository.findByIdAndAccounts_Users_Id(id, user.getId())
            .orElseThrow(() -> new ApiException(ErrorCode.TRANSACTION_NOT_FOUND));

        updateIfNotNull(request.accountId(), accountId -> transaction
            .setAccounts(accountRepository.findById(accountId)
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND))));
        updateIfNotNull(request.categoryId(), categoryId -> transaction
            .setCategories(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND))));
        updateIfNotNull(request.amount(), transaction::setAmount);
        updateIfNotNull(request.type(), transaction::setType);
        updateIfNotNull(request.transactionDate(), transaction::setTransactionDate);
        updateIfNotNull(request.description(), transaction::setDescription);

        var savedTransaction = transactionRepository.save(transaction);

        return ApiResponse.<TransactionResponse>builder()
            .message("Success updating transaction")
            .data(TransactionResponse.builder()
                .id(savedTransaction.getId())
                .accountName(savedTransaction.getAccounts().getName())
                .accountId(savedTransaction.getAccounts().getId())
                .categoryId(savedTransaction.getCategories().getId())
                .categoryName(savedTransaction.getCategories().getName())
                .type(savedTransaction.getType())
                .amount(savedTransaction.getAmount())
                .transactionDate(savedTransaction.getTransactionDate())
                .createdAt(savedTransaction.getCreatedAt())
                .description(savedTransaction.getDescription())
                .build())
            .errors(null)
            .build();
    }

    @Transactional
    public ApiResponse deleteTransaction(UUID id, User user) {
        var transaction = transactionRepository.findByIdAndAccounts_Users_Id(id, user.getId())
            .orElseThrow(() -> new ApiException(ErrorCode.TRANSACTION_NOT_FOUND));

        var account = transaction.getAccounts();
        transaction.getAccounts().setBalance(account.getBalance().add(transaction.getAmount()));

        transactionRepository.delete(transaction);

        return ApiResponse.builder()
            .message(String.format("Transaction with id %s deleted", id))
            .build();
    }

    private <T> void updateIfNotNull(T value, Consumer<T> setter) {
        Optional.ofNullable(value).ifPresent(setter);
    }
}
