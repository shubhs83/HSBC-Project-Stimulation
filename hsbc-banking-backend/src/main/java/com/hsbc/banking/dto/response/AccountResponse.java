package com.hsbc.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class AccountResponse {
	private String accountNumber;
	private String customerId;
	private String accountType;
	private BigDecimal balance;
	private String currency;
	private String status;
	private LocalDateTime openedAt;
}