package com.hsbc.banking.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

	@NotBlank(message = "Source account is required")
	private String sourceAccountNumber;

	@NotBlank(message = "Destination account is required")
	private String destinationAccountNumber;

	@NotNull(message = "Amount is required")
	@DecimalMin(value = "0.01", message = "Amount must be greater than 0")
	private BigDecimal amount;

	private String currency = "CNY";
	private String remarks;

	@NotBlank(message = "Idempotency key is required")
	private String idempotencyKey;
}