package com.hsbc.banking.controller;

import com.hsbc.banking.dto.request.CreateCustomerRequest;
import com.hsbc.banking.dto.response.*;
import com.hsbc.banking.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

	private final CustomerService customerService;

	@PostMapping
	public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
			@Valid @RequestBody CreateCustomerRequest request, HttpServletRequest httpRequest) {

		CustomerResponse response = customerService.createCustomer(request, httpRequest);
		return ResponseEntity.status(201).body(ApiResponse.success(response, "Customer created successfully."));
	}

	@GetMapping("/{customerId}")
	public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(@PathVariable String customerId) {

		return ResponseEntity
				.ok(ApiResponse.success(customerService.getCustomerById(customerId), "Customer fetched successfully."));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<Page<CustomerResponse>>> searchCustomers(
			@RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		Pageable pageable = PageRequest.of(page, size);
		return ResponseEntity.ok(ApiResponse.success(customerService.searchCustomers(name, pageable),
				"Customers fetched successfully."));
	}
}