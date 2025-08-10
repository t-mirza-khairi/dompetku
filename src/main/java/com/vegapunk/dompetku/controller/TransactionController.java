package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateTransactionRequest;
import com.vegapunk.dompetku.model.request.TransferRequest;
import com.vegapunk.dompetku.model.request.UpdateTransactionRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.model.response.TransactionResponse;
import com.vegapunk.dompetku.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<TransactionResponse>>  createTransaction(
        @RequestBody @Valid CreateTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(transactionService.createTransaction(request));
    }

    @PostMapping(
        path = "/transfer",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse> transfer(
        @RequestBody @Valid TransferRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(transactionService.transfer(request, user));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<TransactionResponse>> getAllTransactions(
        @PageableDefault(sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(transactionService.getAllTransactions(pageable, user));
    }

    @GetMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
        @PathVariable UUID id,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(transactionService.getTransactionById(id, user));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransaction(
        @PathVariable UUID id,
        @RequestBody @Valid UpdateTransactionRequest request,
        @AuthenticationPrincipal User user
    ){
        return ResponseEntity.ok(transactionService.updateTransaction(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(
        @PathVariable UUID id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(transactionService.deleteTransaction(id, user));
    }
}
