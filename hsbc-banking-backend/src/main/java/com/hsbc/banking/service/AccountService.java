package com.hsbc.banking.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hsbc.banking.dto.request.OpenAccountRequest;
import com.hsbc.banking.dto.response.AccountResponse;
import com.hsbc.banking.entity.Account;
import com.hsbc.banking.entity.Customer;
import com.hsbc.banking.entity.Employee;
import com.hsbc.banking.enums.AccountType;
import com.hsbc.banking.exception.AccountNotFoundException;
import com.hsbc.banking.exception.BankingException;
import com.hsbc.banking.exception.CustomerNotFoundException;
import com.hsbc.banking.repository.AccountRepository;
import com.hsbc.banking.repository.CustomerRepository;
import com.hsbc.banking.repository.EmployeeRepository;
import com.hsbc.banking.util.AuditHelper;
import com.hsbc.banking.util.IdGenerator;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

	private final AccountRepository accountRepository;
	private final CustomerRepository customerRepository;
	private final EmployeeRepository employeeRepository;
	private final AuditHelper auditHelper;
	private final IdGenerator idGenerator;

	private static final BigDecimal MIN_SAVINGS = new BigDecimal("100");
	private static final BigDecimal MIN_CURRENT = new BigDecimal("500");

	@Transactional
	public AccountResponse openAccount(OpenAccountRequest request, HttpServletRequest httpRequest) {

		Customer customer = customerRepository.findById(request.getCustomerId())
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + request.getCustomerId()));

		// Minimum deposit check
		BigDecimal minDeposit = request.getAccountType() == AccountType.SAVINGS ? MIN_SAVINGS : MIN_CURRENT;

		if (request.getInitialDeposit().compareTo(minDeposit) < 0) {
			throw new BankingException("Initial deposit does not meet minimum requirement of CNY " + minDeposit);
		}

		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Employee employee = employeeRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		Account account = Account.builder().accountNumber(idGenerator.generateAccountNumber()).customer(customer)
				.accountType(request.getAccountType()).balance(request.getInitialDeposit())
				.currency(request.getCurrency()).build();

		Account saved = accountRepository.save(account);

		auditHelper.log("ACCOUNT_OPENED", saved.getAccountNumber(), "ACCOUNT", employee, httpRequest,
				Map.of("accountNumber", saved.getAccountNumber(), "customerId", customer.getCustomerId()));

		log.info("Account opened: {}", saved.getAccountNumber());
		return mapToResponse(saved);
	}

	public AccountResponse getAccount(String accountNumber) {
		Account account = accountRepository.findById(accountNumber)
				.orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
		return mapToResponse(account);
	}

	private AccountResponse mapToResponse(Account a) {
		return AccountResponse.builder().accountNumber(a.getAccountNumber()).customerId(a.getCustomer().getCustomerId())
				.accountType(a.getAccountType().name()).balance(a.getBalance()).currency(a.getCurrency())
				.status(a.getStatus().name()).openedAt(a.getOpenedAt()).build();
	}

	public List<AccountResponse> getAccountsByCustomer(String customerId) {
		return accountRepository.findByCustomer_CustomerId(customerId).stream().map(this::mapToResponse)
				.collect(java.util.stream.Collectors.toList());
	}
	
}