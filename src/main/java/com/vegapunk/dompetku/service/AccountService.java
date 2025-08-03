package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.Account;
import com.vegapunk.dompetku.model.request.CreateAccountRequest;
import com.vegapunk.dompetku.model.response.AccountResponse;
import com.vegapunk.dompetku.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountResponse createAccount(CreateAccountRequest request) {
        if(accountRepository.existsByName(request.name())){
            throw new ApiException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        var account = Account.builder()
            .name(request.name())
            .type(request.type())
            .initialBalance(request.initialBalance())
            .build();

        var savedAccount = accountRepository.save(account);

        return AccountResponse.builder()
            .id(savedAccount.getId())
            .name(savedAccount.getName())
            .type(savedAccount.getType())
            .balance(savedAccount.getInitialBalance())
            .currencyCode(savedAccount.getCurrencyCode())
            .createdAt(savedAccount.getCreatedAt())
            .build();
    }
}
