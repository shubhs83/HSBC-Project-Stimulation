package com.hsbc.banking.service;

import com.hsbc.banking.dto.request.LoginRequest;
import com.hsbc.banking.dto.response.AuthResponse;
import com.hsbc.banking.entity.Employee;
import com.hsbc.banking.repository.EmployeeRepository;
import com.hsbc.banking.security.JwtTokenProvider;
import com.hsbc.banking.util.AuditHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

	private final EmployeeRepository employeeRepository;
	private final JwtTokenProvider jwtTokenProvider;
	private final AuthenticationManager authenticationManager;
	private final PasswordEncoder passwordEncoder;
	private final AuditHelper auditHelper;

	private static final int MAX_FAILED_ATTEMPTS = 5;

	@Transactional
	public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {

		Employee employee = employeeRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new BadCredentialsException("Invalid username or password."));

		// Check if account is locked
		if (employee.isLocked()) {
			throw new LockedException("Account locked. Contact administrator.");
		}

		// Validate password manually
		if (!passwordEncoder.matches(request.getPassword(), employee.getPasswordHash())) {
			handleFailedLogin(employee);
			throw new BadCredentialsException("Invalid username or password.");
		}

		// Reset failed attempts on success
		employee.setFailedLoginCount(0);
		employeeRepository.save(employee);

		// Generate tokens
		String accessToken = jwtTokenProvider.generateAccessToken(employee.getUsername(), employee.getRole().name());
		String refreshToken = jwtTokenProvider.generateRefreshToken(employee.getUsername());

		// Audit log
		auditHelper.log("LOGIN_SUCCESS", employee.getEmployeeId().toString(), "EMPLOYEE", employee, httpRequest,
				Map.of("username", employee.getUsername()));

		log.info("Employee {} logged in successfully", employee.getUsername());

		return AuthResponse.builder().accessToken(accessToken).refreshToken(refreshToken).tokenType("Bearer")
				.expiresIn(900).role(employee.getRole().name()).build();
	}

	@Transactional
	public AuthResponse refresh(String refreshToken) {
		if (!jwtTokenProvider.validateToken(refreshToken)) {
			throw new BadCredentialsException("Invalid or expired refresh token.");
		}

		String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
		Employee employee = employeeRepository.findByUsername(username)
				.orElseThrow(() -> new BadCredentialsException("Employee not found."));

		String newAccessToken = jwtTokenProvider.generateAccessToken(employee.getUsername(), employee.getRole().name());

		return AuthResponse.builder().accessToken(newAccessToken).tokenType("Bearer").expiresIn(900).build();
	}

	private void handleFailedLogin(Employee employee) {
		int attempts = employee.getFailedLoginCount() + 1;
		employee.setFailedLoginCount(attempts);

		if (attempts >= MAX_FAILED_ATTEMPTS) {
			employee.setLocked(true);
			log.warn("Account locked for user: {}", employee.getUsername());
		}
		employeeRepository.save(employee);
	}
}