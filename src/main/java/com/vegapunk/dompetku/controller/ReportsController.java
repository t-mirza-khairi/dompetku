package com.vegapunk.dompetku.controller;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.BudgetStatusResponse;
import com.vegapunk.dompetku.model.response.SummaryResponse;
import com.vegapunk.dompetku.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportService reportService;

    @GetMapping(
        path = "/summary"
    )
    public ResponseEntity<ApiResponse<SummaryResponse>> getSummary(
        @AuthenticationPrincipal User user,
        @RequestParam Integer year,
        @RequestParam Integer month
    ) {
        return ResponseEntity.ok(reportService.
            getSummary(user, year, month));
    }

    @GetMapping(
        path = "/budget-status"
    )
    public ResponseEntity<ApiResponse<List<BudgetStatusResponse>>> getBudgetStatus(
        @AuthenticationPrincipal User user,
        @RequestParam Integer year,
        @RequestParam Integer month
    ) {
        return ResponseEntity.ok(reportService.getBudgetStatus(user, year, month));
    }
}
