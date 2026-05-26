package com.hsbc.banking.controller;

import com.hsbc.banking.dto.request.LoanDecisionRequest;
import com.hsbc.banking.dto.response.*;
import com.hsbc.banking.service.LoanService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Page<LoanResponse>>> getQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());
        return ResponseEntity.ok(
                ApiResponse.success(
                        loanService.getPendingQueue(pageable),
                        "Loan queue fetched."));
    }

    @PostMapping("/{loanId}/approve")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<LoanResponse>> approve(
            @PathVariable String loanId,
            @RequestBody LoanDecisionRequest request,
            HttpServletRequest httpRequest) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        loanService.approveLoan(loanId, request, httpRequest),
                        "Loan approved successfully."));
    }

    @PostMapping("/{loanId}/reject")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<LoanResponse>> reject(
            @PathVariable String loanId,
            @RequestBody LoanDecisionRequest request,
            HttpServletRequest httpRequest) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        loanService.rejectLoan(loanId, request, httpRequest),
                        "Loan rejected successfully."));
    }

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LoanResponse>> apply(
            @RequestParam String customerId,
            @RequestParam BigDecimal amount,
            HttpServletRequest httpRequest) {

        return ResponseEntity.status(201)
                .body(ApiResponse.success(
                        loanService.createLoanApplication(
                                customerId, amount, httpRequest),
                        "Loan application submitted."));
    }
}