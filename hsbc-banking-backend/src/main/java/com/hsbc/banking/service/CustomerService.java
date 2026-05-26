package com.hsbc.banking.service;

import com.hsbc.banking.dto.request.CreateCustomerRequest;
import com.hsbc.banking.dto.response.CustomerResponse;
import com.hsbc.banking.entity.Customer;
import com.hsbc.banking.entity.Employee;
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
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final EmployeeRepository employeeRepository;
	private final AuditHelper auditHelper;
	private final IdGenerator idGenerator;

	@Transactional
	public CustomerResponse createCustomer(CreateCustomerRequest request, HttpServletRequest httpRequest) {

		if (customerRepository.existsByEmail(request.getEmail())) {
			throw new EmailAlreadyExistsException("Email already registered.");
		}

		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Employee employee = employeeRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		Customer customer = Customer.builder().customerId(idGenerator.generateCustomerId())
				.fullName(request.getFullName()).email(request.getEmail()).phone(request.getPhone())
				.dateOfBirth(request.getDateOfBirth()).address(request.getAddress()).createdBy(employee).build();

		Customer saved = customerRepository.save(customer);

		auditHelper.log("CUSTOMER_CREATED", saved.getCustomerId(), "CUSTOMER", employee, httpRequest,
				Map.of("customerId", saved.getCustomerId(), "email", saved.getEmail()));

		log.info("Customer created: {}", saved.getCustomerId());
		return mapToResponse(saved);
	}

	public CustomerResponse getCustomerById(String customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
		return mapToResponse(customer);
	}

	public Page<CustomerResponse> searchCustomers(String name, Pageable pageable) {
		return customerRepository.findByFullNameContainingIgnoreCase(name, pageable).map(this::mapToResponse);
	}

	private CustomerResponse mapToResponse(Customer c) {
		return CustomerResponse.builder().customerId(c.getCustomerId()).fullName(c.getFullName()).email(c.getEmail())
				.phone(c.getPhone()).status(c.getStatus().name()).createdAt(c.getCreatedAt()).build();
	}
}