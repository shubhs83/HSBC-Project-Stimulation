package com.hsbc.banking.service;

import com.hsbc.banking.dto.request.LoanDecisionRequest;
import com.hsbc.banking.dto.response.LoanResponse;
import com.hsbc.banking.entity.*;
import com.hsbc.banking.enums.LoanStatus;
import com.hsbc.banking.exception.*;
import com.hsbc.banking.repository.*;
import com.hsbc.banking.util.AuditHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditHelper auditHelper;

    public Page<LoanResponse> getPendingQueue(Pageable pageable) {
        return loanRepository
                .findByStatus(LoanStatus.PENDING, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public LoanResponse approveLoan(String loanId,
                                     LoanDecisionRequest request,
                                     HttpServletRequest httpRequest) {

        LoanApplication loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(
                        "Loan not found: " + loanId));

        // Check customer default
        boolean hasDefault = loanRepository
                .existsByCustomer_CustomerIdAndStatus(
                        loan.getCustomer().getCustomerId(),
                        LoanStatus.DEFAULTED);

        if (hasDefault) {
            throw new CustomerHasDefaultException(
                    "Customer has unresolved defaulted loan.");
        }

        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        Employee officer = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAmount(request.getApprovedAmount());
        loan.setOfficerRemarks(request.getRemarks());
        loan.setReviewedBy(officer);
        loan.setReviewedAt(LocalDateTime.now());

        LoanApplication saved = loanRepository.save(loan);

        auditHelper.log("LOAN_APPROVED", saved.getLoanId(),
                "LOAN", officer, httpRequest,
                Map.of("loanId", saved.getLoanId(),
                       "approvedAmount",
                       request.getApprovedAmount().toString()));

        log.info("Loan approved: {}", saved.getLoanId());
        return mapToResponse(saved);
    }

    @Transactional
    public LoanResponse rejectLoan(String loanId,
                                    LoanDecisionRequest request,
                                    HttpServletRequest httpRequest) {

        LoanApplication loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(
                        "Loan not found: " + loanId));

        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        Employee officer = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        loan.setStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(request.getRejectionReason());
        loan.setOfficerRemarks(request.getRemarks());
        loan.setReviewedBy(officer);
        loan.setReviewedAt(LocalDateTime.now());

        LoanApplication saved = loanRepository.save(loan);

        auditHelper.log("LOAN_REJECTED", saved.getLoanId(),
                "LOAN", officer, httpRequest,
                Map.of("loanId", saved.getLoanId(),
                       "reason", request.getRejectionReason()));

        log.info("Loan rejected: {}", saved.getLoanId());
        return mapToResponse(saved);
    }

    @Transactional
    public LoanResponse createLoanApplication(String customerId,
                                               java.math.BigDecimal amount,
                                               HttpServletRequest httpRequest) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found: " + customerId));

        String loanId = "LOAN-" +
                java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter
                                .ofPattern("yyyyMMdd")) +
                "-" + String.format("%03d",
                        (int)(Math.random() * 999));

        LoanApplication loan = LoanApplication.builder()
                .loanId(loanId)
                .customer(customer)
                .requestedAmount(amount)
                .build();

        LoanApplication saved = loanRepository.save(loan);
        log.info("Loan application created: {}", saved.getLoanId());
        return mapToResponse(saved);
    }

    private LoanResponse mapToResponse(LoanApplication l) {
        return LoanResponse.builder()
                .loanId(l.getLoanId())
                .customerId(l.getCustomer().getCustomerId())
                .requestedAmount(l.getRequestedAmount())
                .approvedAmount(l.getApprovedAmount())
                .status(l.getStatus().name())
                .rejectionReason(l.getRejectionReason())
                .reviewedAt(l.getReviewedAt())
                .build();
    }
}