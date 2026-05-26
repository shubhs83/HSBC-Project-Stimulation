package com.hsbc.banking.util;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class IdGenerator {

	private final AtomicInteger counter = new AtomicInteger(1000);

	public String generateCustomerId() {
		return "CUST-" + String.format("%06d", counter.incrementAndGet());
	}

	public String generateAccountNumber() {
		long timestamp = System.currentTimeMillis();
		int random = (int) (Math.random() * 9999);
		return String.format("%016d", timestamp % 10000000000000000L + random);
	}

	public String generateLoanId() {
		String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		return "LOAN-" + date + "-" + String.format("%03d", counter.incrementAndGet());
	}

	public String generateTransactionReference() {
		return "TXN-" + System.currentTimeMillis() + "-" + String.format("%03d", counter.incrementAndGet());
	}
}