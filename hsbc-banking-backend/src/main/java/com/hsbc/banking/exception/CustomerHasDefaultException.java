package com.hsbc.banking.exception;

public class CustomerHasDefaultException extends BankingException {
	public CustomerHasDefaultException(String message) {
		super(message);
	}
}