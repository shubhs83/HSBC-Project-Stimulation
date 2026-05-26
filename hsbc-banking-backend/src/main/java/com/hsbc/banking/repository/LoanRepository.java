package com.hsbc.banking.repository;

import com.hsbc.banking.entity.LoanApplication;
import com.hsbc.banking.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanRepository extends JpaRepository<LoanApplication, String> {
    Page<LoanApplication> findByStatus(LoanStatus status, Pageable pageable);
    boolean existsByCustomer_CustomerIdAndStatus(String customerId, LoanStatus status);
}