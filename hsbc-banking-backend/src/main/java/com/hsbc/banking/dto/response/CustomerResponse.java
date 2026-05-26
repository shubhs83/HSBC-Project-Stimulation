package com.hsbc.banking.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CustomerResponse {
	private String customerId;
	private String fullName;
	private String email;
	private String phone;
	private String status;
	private LocalDateTime createdAt;
}