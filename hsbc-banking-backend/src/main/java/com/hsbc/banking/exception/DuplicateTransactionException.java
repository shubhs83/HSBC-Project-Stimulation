package com.hsbc.banking.exception;

public class DuplicateTransactionException extends BankingException {
	public DuplicateTransactionException(String message) {
		super(message);
	}
}