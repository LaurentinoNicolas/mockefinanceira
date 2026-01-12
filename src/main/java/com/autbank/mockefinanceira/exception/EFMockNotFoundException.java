package com.autbank.mockefinanceira.exception;

public class EFMockNotFoundException extends Exception{

	public EFMockNotFoundException(String message) {
		super(message);
	}

	public EFMockNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}
}
