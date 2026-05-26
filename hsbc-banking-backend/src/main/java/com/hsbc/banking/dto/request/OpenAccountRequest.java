package com.hsbc.banking.dto.request;

import com.hsbc.banking.enums.AccountType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OpenAccountRequest {

	@NotBlank(message = "Customer ID is required")
	private String customerId;

	@NotNull(message = "Account type is required")
	private AccountType accountType;

	@NotNull(message = "Initial deposit is required")
	@DecimalMin(value = "0.01", message = "Initial deposit must be greater than 0")
	private BigDecimal initialDeposit;

	private String currency = "CNY";
}