package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Account;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.CurrencyCode;
import com.vegapunk.dompetku.model.request.CreateAccountRequest;
import com.vegapunk.dompetku.model.request.UpdateAccountRequest;
import com.vegapunk.dompetku.model.response.AccountResponse;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.repository.AccountRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public ApiResponse<AccountResponse> createAccount(CreateAccountRequest request, User user) {
        if(accountRepository.existsByUsersAndNameIgnoreCaseAndDeletedAtIsNull(user, request.name())){
            throw new ApiException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        var account = Account.builder()
            .users(user)
            .name(request.name())
            .type(request.type())
            .currencyCode(CurrencyCode.IDR)
            .balance(BigDecimal.ZERO)
            .build();

        var savedAccount = accountRepository.save(account);

        return ApiResponse.<AccountResponse>builder()
            .message("Success creating account")
            .data(AccountResponse.builder()
                .id(savedAccount.getId())
                .name(savedAccount.getName())
                .type(savedAccount.getType())
                .balance(savedAccount.getBalance())
                .currencyCode(savedAccount.getCurrencyCode())
                .createdAt(savedAccount.getCreatedAt())
                .build()
            )
            .errors(null)
            .build();
    }

    @Transactional(readOnly = true)
    public PagedResponse<AccountResponse> getAllAccounts(Pageable pageable, User user) {
        var accounts = accountRepository.findByUsersAndDeletedAtIsNull(user, pageable);

        var content = accounts.stream()
            .map(account -> AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .type(account.getType())
                .currencyCode(account.getCurrencyCode())
                .createdAt(account.getCreatedAt())
                .build()
            ).toList();

        return PagedResponse.<AccountResponse>builder()
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .content(content)
            .last(accounts.isLast())
            .totalElements(accounts.getTotalElements())
            .totalPages(accounts.getTotalPages())
            .build();
    }

    public ApiResponse<AccountResponse> getAccountById(UUID id, User user) {
        var account = accountRepository.findByIdAndUsersAndDeletedAtIsNull(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        return ApiResponse.<AccountResponse>builder()
            .message(String.format("Account with id %s found", id))
            .data(AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .type(account.getType())
                .currencyCode(account.getCurrencyCode())
                .createdAt(account.getCreatedAt())
                .build())
            .errors(null)
            .build();
    }


    public ApiResponse<AccountResponse> updateAccount(UUID id, @Valid UpdateAccountRequest request, User user) {
        var account = accountRepository.findByIdAndUsersAndDeletedAtIsNull(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        account.setName(request.name());

        var savedAccount = accountRepository.save(account);

        return ApiResponse.<AccountResponse>builder()
            .message(String.format("Account with id %s updated", id))
            .data(AccountResponse.builder()
                .id(savedAccount.getId())
                .name(savedAccount.getName())
                .type(savedAccount.getType())
                .balance(savedAccount.getBalance())
                .currencyCode(savedAccount.getCurrencyCode())
                .createdAt(savedAccount.getCreatedAt())
                .build())
            .errors(null)
            .build();
    }

    @Transactional
    public ApiResponse deleteAccount(UUID id, User user) {
        var account = accountRepository.findByIdAndUsersAndDeletedAtIsNull(id, user)
            .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND));

        accountRepository.softDelete(account.getId());

        return ApiResponse.builder()
            .message(String.format("Account with id %s deleted", id))
            .errors(null)
            .build();
    }
}

