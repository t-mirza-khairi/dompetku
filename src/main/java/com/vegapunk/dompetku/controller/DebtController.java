package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.request.CreateDebtRequest;
import com.vegapunk.dompetku.model.request.PayDebtRequest;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.DebtResponse;
import com.vegapunk.dompetku.model.response.DeptResponse;
import com.vegapunk.dompetku.model.response.PagedResponse;
import com.vegapunk.dompetku.service.DebtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/debts")
public class DebtController {

    private final DebtService deptService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<DeptResponse>> createDebt(
        @RequestBody @Valid CreateDebtRequest request,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(deptService.createDebt(request, user));
    }

    @PostMapping(
        path = "/{id}/settle",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse> payDebt(
        @PathVariable UUID id,
        @RequestBody @Valid PayDebtRequest request,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(deptService.payDebt(id, request, user));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<DebtResponse>> getAllDebts(
        @PageableDefault(sort = "dueDate", direction = Sort.Direction.DESC) Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(deptService.getAllDebts(pageable, user));
    }
}
