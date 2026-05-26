package com.hsbc.banking.repository;

import com.hsbc.banking.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    boolean existsByEmail(String email);
    Optional<Customer> findByEmail(String email);
    Page<Customer> findByFullNameContainingIgnoreCase(String name, Pageable pageable);
}