package com.amigoscode.interview.exception;

public class ConstraintViolationException extends AppException {
    public ConstraintViolationException(String message) {
        super(message);
    }

    public ConstraintViolationException(String message, Throwable cause) {
        super(message, cause);
    }
}
