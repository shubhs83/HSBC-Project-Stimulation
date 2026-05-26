package com.hsbc.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class LoanResponse {
	private String loanId;
	private String customerId;
	private BigDecimal requestedAmount;
	private BigDecimal approvedAmount;
	private String status;
	private String rejectionReason;
	private LocalDateTime reviewedAt;
}