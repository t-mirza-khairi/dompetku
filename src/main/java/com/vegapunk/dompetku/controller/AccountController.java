package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateAccountRequest;
import com.vegapunk.dompetku.model.request.UpdateAccountRequest;
import com.vegapunk.dompetku.model.response.AccountResponse;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.model.response.Response;
import com.vegapunk.dompetku.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
        @RequestBody @Valid CreateAccountRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request, user));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<AccountResponse>> getAllAccounts(
        @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(accountService.getAllAccounts(pageable, user));
    }

    @GetMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(
        @PathVariable UUID id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(accountService.getAccountById(id, user));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AccountResponse>> updateAccount(
        @PathVariable UUID id,
        @RequestBody @Valid UpdateAccountRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(accountService.updateAccount(id, request, user));
    }

    @DeleteMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse> deleteAccount(
        @PathVariable UUID id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(accountService.deleteAccount(id, user));
    }
}
