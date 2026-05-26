package com.hsbc.banking.controller;

import com.hsbc.banking.dto.request.TransferRequest;
import com.hsbc.banking.dto.response.*;
import com.hsbc.banking.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            @Valid @RequestBody TransferRequest request,
            HttpServletRequest httpRequest) {

        TransactionResponse response = transactionService
                .transferFunds(request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success(response, "Transfer successful."));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getHistory(
            @RequestParam String accountNumber,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        return ResponseEntity.ok(
                ApiResponse.success(
                        transactionService.getHistory(
                                accountNumber, from, to, pageable),
                        "Transactions fetched."));
    }
}