package com.bank.inheritance;

import com.bank.encapsulation.Money;
import java.util.Objects;

/**
 * Savings account enforcing a minimum balance floor while earning 4.0% interest and $0 fee.
 *
 * <p>Demonstrates constructor chaining ({@code this(...)}) and multilevel inheritance.
 */
public class SavingsAccount extends WithdrawableAccount {

    public static final Money DEFAULT_MINIMUM_BALANCE = Money.usd(100.00);
    public static final double DEFAULT_INTEREST_RATE = 0.04;

    private final Money minimumBalance;

    /** Overloaded constructor using the standard $100.00 minimum balance. */
    public SavingsAccount(
            String accountId, String ownerName, String ownerEmail, Money initialBalance) {
        this(accountId, ownerName, ownerEmail, initialBalance, DEFAULT_MINIMUM_BALANCE);
    }

    public SavingsAccount(
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            Money minimumBalance) {
        super(accountId, ownerName, ownerEmail, initialBalance);
        Objects.requireNonNull(minimumBalance, "Minimum balance must not be null");
        this.minimumBalance = minimumBalance;
    }

    public Money getMinimumBalance() {
        return minimumBalance;
    }

    @Override
    public Money getAvailableForWithdrawal() {
        Money excess = getBalance().subtract(minimumBalance);
        return excess.isPositive() ? excess : Money.ZERO;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public Money calculateInterest() {
        return getBalance().isPositive() ? getBalance().multiply(DEFAULT_INTEREST_RATE) : Money.ZERO;
    }

    @Override
    public Money calculateFee() {
        return Money.ZERO;
    }

    @Override
    protected String getStatementFooter() {
        return "Savings Account | Min Balance: " + minimumBalance + " | Rate: 4.0%";
    }
}
