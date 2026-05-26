package com.hsbc.banking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hsbc.banking.dto.request.OpenAccountRequest;
import com.hsbc.banking.dto.response.AccountResponse;
import com.hsbc.banking.dto.response.ApiResponse;
import com.hsbc.banking.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> openAccount(
            @Valid @RequestBody OpenAccountRequest request,
            HttpServletRequest httpRequest) {

        AccountResponse response = accountService.openAccount(request, httpRequest);
        return ResponseEntity.status(201)
                .body(ApiResponse.success(response, "Account opened successfully."));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccount(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        accountService.getAccount(accountNumber),
                        "Account fetched successfully."));
    }
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccountsByCustomer(
            @PathVariable String customerId) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        accountService.getAccountsByCustomer(customerId),
                        "Accounts fetched."));
    }
}