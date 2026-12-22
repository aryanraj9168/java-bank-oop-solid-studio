package com.bank.encapsulation;

/**
 * Thrown when an operation is attempted on an account whose status prohibits it (e.g. FROZEN/CLOSED).
 */
public class AccountStateException extends BankException {

    public AccountStateException(String message) {
        super("ERR_ACCOUNT_STATE", message);
    }
}
