package com.hsbc.banking.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hsbc.banking.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee,UUID> {

	Optional<Employee> findByUsername(String username);
	boolean existsByEmail(String email);
}
