package com.hsbc.banking.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ApiResponse<T> {
	private boolean success;
	private String timestamp;
	private T data;
	private String message;

	public static <T> ApiResponse<T> success(T data, String message) {
		return ApiResponse.<T>builder().success(true).timestamp(LocalDateTime.now().toString()).data(data)
				.message(message).build();
	}
}