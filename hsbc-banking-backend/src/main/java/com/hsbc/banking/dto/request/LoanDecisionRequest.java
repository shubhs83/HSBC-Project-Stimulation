package com.hsbc.banking.dto.request;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanDecisionRequest {
	private String remarks;
	private BigDecimal approvedAmount;
	private String rejectionReason;
}