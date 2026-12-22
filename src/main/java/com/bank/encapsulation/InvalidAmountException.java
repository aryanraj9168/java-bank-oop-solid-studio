package com.bank.encapsulation;

/**
 * Thrown when a monetary operation receives a null, zero, or negative amount.
 */
public class InvalidAmountException extends BankException {

    public InvalidAmountException(String message) {
        super("ERR_INVALID_AMOUNT", message);
    }
}
