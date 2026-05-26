package com.hsbc.banking.exception;

public class AccountInactiveException extends BankingException {
	public AccountInactiveException(String message) {
		super(message);
	}
}