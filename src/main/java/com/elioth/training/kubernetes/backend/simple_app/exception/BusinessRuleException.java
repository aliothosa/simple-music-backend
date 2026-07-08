package com.elioth.training.kubernetes.backend.simple_app.exception;

public class BusinessRuleException extends RuntimeException {

	public BusinessRuleException(String message) {
		super(message);
	}
}
