package com.hsbc.banking.exception;

public class LoanNotFoundException extends BankingException {
	public LoanNotFoundException(String message) {
		super(message);
	}
}