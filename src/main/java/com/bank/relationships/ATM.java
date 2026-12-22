package com.bank.relationships;

import com.bank.abstraction.Depositable;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.InvalidAmountException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import java.util.Objects;

/**
 * Segregated ATM device implementing only {@link Depositable} and {@link Withdrawable} (ISP).
 *
 * <p>Demonstrates <b>Association</b> ("uses-a"): interacts transiently with customer accounts
 * without owning them.
 */
public class ATM implements Depositable, Withdrawable {

    private final String terminalId;
    private Money cashOnHand;

    public ATM(String terminalId, Money initialCash) {
        if (terminalId == null || terminalId.isBlank()) {
            throw new IllegalArgumentException("Terminal ID must not be blank");
        }
        Objects.requireNonNull(initialCash, "Initial cash must not be null");
        if (initialCash.isNegative()) {
            throw new InvalidAmountException("Initial ATM cash cannot be negative");
        }
        this.terminalId = terminalId.trim();
        this.cashOnHand = initialCash;
    }

    @Override
    public void deposit(Money amount) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("ATM deposit amount must be positive");
        }
        cashOnHand = cashOnHand.add(amount);
    }

    @Override
    public void withdraw(Money amount) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("ATM withdrawal amount must be positive");
        }
        if (amount.isGreaterThan(cashOnHand)) {
            throw new InsufficientFundsException(amount, cashOnHand);
        }
        cashOnHand = cashOnHand.subtract(amount);
    }

    /** Association: dispenses physical cash from ATM while debiting the customer's withdrawable account. */
    public void dispenseCashFor(WithdrawableAccount account, Money amount) {
        Objects.requireNonNull(account, "Account must not be null");
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("Dispense amount must be positive");
        }
        if (amount.isGreaterThan(cashOnHand)) {
            throw new InsufficientFundsException(amount, cashOnHand);
        }
        account.withdraw(amount, "ATM withdrawal (" + terminalId + ")");
        cashOnHand = cashOnHand.subtract(amount);
    }

    /** Association: accepts physical cash into ATM while crediting any depositable account. */
    public void acceptCashFor(Account account, Money amount) {
        Objects.requireNonNull(account, "Account must not be null");
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("Deposit amount must be positive");
        }
        account.deposit(amount, "ATM cash deposit (" + terminalId + ")");
        cashOnHand = cashOnHand.add(amount);
    }

    public String getTerminalId() {
        return terminalId;
    }

    public Money getCashOnHand() {
        return cashOnHand;
    }

    @Override
    public String toString() {
        return "ATM{" + terminalId + ", cashOnHand=" + cashOnHand + "}";
    }
}
