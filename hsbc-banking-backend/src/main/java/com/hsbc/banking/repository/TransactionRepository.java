package com.hsbc.banking.repository;

import com.hsbc.banking.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    Page<Transaction> findBySourceAccount_AccountNumberAndCreatedAtBetween(
            String accountNumber, LocalDateTime from, LocalDateTime to, Pageable pageable);
}