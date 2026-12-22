package com.bank.encapsulation;

/**
 * Abstract base class for all Bank domain exceptions.
 *
 * <p>Demonstrates inheritance applied to exception design with structured error codes.
 */
public abstract class BankException extends RuntimeException {

    private final String errorCode;

    protected BankException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected BankException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
