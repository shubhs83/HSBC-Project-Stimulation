package com.hsbc.banking.exception;

public class CustomerNotFoundException extends BankingException {
	public CustomerNotFoundException(String message) {
		super(message);
	}
}