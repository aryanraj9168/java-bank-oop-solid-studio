package com.bank.encapsulation;

/**
 * Thrown when a withdrawal or debit exceeds the permitted available funds.
 */
public class InsufficientFundsException extends BankException {

    private final Money requested;
    private final Money available;

    public InsufficientFundsException(Money requested, Money available) {
        super(
                "ERR_INSUFFICIENT_FUNDS",
                "Insufficient funds: requested " + requested + ", available " + available);
        this.requested = requested;
        this.available = available;
    }

    public Money getRequested() {
        return requested;
    }

    public Money getAvailable() {
        return available;
    }
}
