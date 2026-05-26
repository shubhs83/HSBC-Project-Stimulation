package com.hsbc.banking.config;

import com.hsbc.banking.entity.Employee;
import com.hsbc.banking.enums.Role;
import com.hsbc.banking.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {

		// Admin
		if (employeeRepository.findByUsername("admin").isEmpty()) {
			employeeRepository
					.save(Employee.builder().username("admin").passwordHash(passwordEncoder.encode("Admin@1234"))
							.fullName("System Administrator").email("admin@hsbcchina.internal").role(Role.SYSTEM_ADMIN)
							.failedLoginCount(0).isLocked(false).build());
			log.info("✅ Admin user created");
		} else {
			log.info("✅ Admin user already exists");
		}

		// Bank Employee
		if (employeeRepository.findByUsername("emp001").isEmpty()) {
			employeeRepository
					.save(Employee.builder().username("emp001").passwordHash(passwordEncoder.encode("Employee@1234"))
							.fullName("Test Bank Employee").email("emp001@hsbcchina.internal").role(Role.BANK_EMPLOYEE)
							.failedLoginCount(0).isLocked(false).build());
			log.info("✅ Bank employee created");
		}

		// Loan Officer
		if (employeeRepository.findByUsername("lo001").isEmpty()) {
			employeeRepository
					.save(Employee.builder().username("lo001").passwordHash(passwordEncoder.encode("LoanOfficer@1234"))
							.fullName("Test Loan Officer").email("lo001@hsbcchina.internal").role(Role.LOAN_OFFICER)
							.failedLoginCount(0).isLocked(false).build());
			log.info("✅ Loan officer created");
		}
	}
}