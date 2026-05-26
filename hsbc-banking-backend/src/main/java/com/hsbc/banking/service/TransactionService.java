package com.hsbc.banking.service;

import com.hsbc.banking.dto.request.TransferRequest;
import com.hsbc.banking.dto.response.TransactionResponse;
import com.hsbc.banking.entity.*;
import com.hsbc.banking.enums.TransactionStatus;
import com.hsbc.banking.exception.*;
import com.hsbc.banking.repository.*;
import com.hsbc.banking.util.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditHelper auditHelper;
    private final IdGenerator idGenerator;

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("500000");
    private static final BigDecimal FRAUD_THRESHOLD = new BigDecimal("100000");

    @Transactional(isolation = Isolation.SERIALIZABLE,
                   rollbackFor = Exception.class)
    public TransactionResponse transferFunds(TransferRequest request,
                                             HttpServletRequest httpRequest) {

        // Idempotency check
        if (transactionRepository.findByIdempotencyKey(
                request.getIdempotencyKey()).isPresent()) {
            throw new DuplicateTransactionException(
                    "Transaction already processed.");
        }

        // Fetch accounts with pessimistic lock
        Account source = accountRepository
                .findByAccountNumberWithLock(request.getSourceAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Source account not found."));

        Account dest = accountRepository
                .findByAccountNumberWithLock(request.getDestinationAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Destination account not found."));

        // Validate accounts active
        if (!source.getStatus().name().equals("ACTIVE")) {
            throw new AccountInactiveException("Source account is not active.");
        }
        if (!dest.getStatus().name().equals("ACTIVE")) {
            throw new AccountInactiveException("Destination account is not active.");
        }

        // Balance check
        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient funds in source account.");
        }

        // Daily limit reset check
        if (!source.getDailyResetDate().equals(LocalDate.now())) {
            source.setDailyTransferUsed(BigDecimal.ZERO);
            source.setDailyResetDate(LocalDate.now());
        }

        // Daily limit check
        BigDecimal newDailyTotal = source.getDailyTransferUsed()
                .add(request.getAmount());
        if (newDailyTotal.compareTo(DAILY_LIMIT) > 0) {
            throw new DailyLimitExceededException(
                    "Daily transfer limit of CNY 500,000 exceeded.");
        }

        // Get employee
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Debit + Credit
        source.debit(request.getAmount());
        dest.credit(request.getAmount());
        accountRepository.save(source);
        accountRepository.save(dest);

        // Fraud flag
        boolean fraudFlag = request.getAmount()
                .compareTo(FRAUD_THRESHOLD) > 0;

        // Build transaction record
        Transaction transaction = Transaction.builder()
                .referenceNumber(idGenerator.generateTransactionReference())
                .sourceAccount(source)
                .destinationAccount(dest)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .fraudFlag(fraudFlag)
                .idempotencyKey(request.getIdempotencyKey())
                .remarks(request.getRemarks())
                .initiatedBy(employee)
                .build();

        Transaction saved = transactionRepository.save(transaction);

        // Audit
        auditHelper.log("TRANSFER", saved.getReferenceNumber(),
                "TRANSACTION", employee, httpRequest,
                Map.of("from", source.getAccountNumber(),
                       "to", dest.getAccountNumber(),
                       "amount", request.getAmount().toString()));

        log.info("Transfer success: {}", saved.getReferenceNumber());

        return mapToResponse(saved);
    }

    public Page<TransactionResponse> getHistory(String accountNumber,
                                                 LocalDateTime from,
                                                 LocalDateTime to,
                                                 Pageable pageable) {
        if (from == null) from = LocalDateTime.now().minusMonths(1);
        if (to == null) to = LocalDateTime.now();

        return transactionRepository
                .findBySourceAccount_AccountNumberAndCreatedAtBetween(
                        accountNumber, from, to, pageable)
                .map(this::mapToResponse);
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return TransactionResponse.builder()
                .transactionReference(t.getReferenceNumber())
                .sourceAccountNumber(t.getSourceAccount().getAccountNumber())
                .destinationAccountNumber(t.getDestinationAccount().getAccountNumber())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus().name())
                .fraudFlag(t.isFraudFlag())
                .processedAt(t.getCreatedAt())
                .build();
    }
}