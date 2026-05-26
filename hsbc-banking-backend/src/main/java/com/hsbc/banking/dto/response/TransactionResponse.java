package com.hsbc.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class TransactionResponse {
	private String transactionReference;
	private String sourceAccountNumber;
	private String destinationAccountNumber;
	private BigDecimal amount;
	private String currency;
	private String status;
	private boolean fraudFlag;
	private LocalDateTime processedAt;
}