package com.bank.encapsulation;

/**
 * Thrown when a requested account ID cannot be found in the bank repository.
 */
public class AccountNotFoundException extends BankException {

    private final String accountId;

    public AccountNotFoundException(String accountId) {
        super("ERR_ACCOUNT_NOT_FOUND", "Account not found: " + accountId);
        this.accountId = accountId;
    }

    public String getAccountId() {
        return accountId;
    }
}
