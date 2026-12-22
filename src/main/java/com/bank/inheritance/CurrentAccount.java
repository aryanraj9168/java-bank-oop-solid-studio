package com.bank.inheritance;

import com.bank.encapsulation.Money;
import java.util.Objects;

/**
 * Current/checking account offering an overdraft buffer and a conditional maintenance fee.
 */
public class CurrentAccount extends WithdrawableAccount {

    public static final Money DEFAULT_OVERDRAFT_LIMIT = Money.usd(500.00);
    public static final Money MONTHLY_MAINTENANCE_FEE = Money.usd(10.00);
    public static final Money FEE_WAIVER_THRESHOLD = Money.usd(2500.00);
    public static final double DEFAULT_INTEREST_RATE = 0.01;

    private final Money overdraftLimit;

    public CurrentAccount(
            String accountId, String ownerName, String ownerEmail, Money initialBalance) {
        this(accountId, ownerName, ownerEmail, initialBalance, DEFAULT_OVERDRAFT_LIMIT);
    }

    public CurrentAccount(
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            Money overdraftLimit) {
        super(accountId, ownerName, ownerEmail, initialBalance);
        Objects.requireNonNull(overdraftLimit, "Overdraft limit must not be null");
        this.overdraftLimit = overdraftLimit;
    }

    public Money getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public Money getAvailableForWithdrawal() {
        Money totalAvailable = getBalance().add(overdraftLimit);
        return totalAvailable.isPositive() ? totalAvailable : Money.ZERO;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public Money calculateInterest() {
        return getBalance().isPositive() ? getBalance().multiply(DEFAULT_INTEREST_RATE) : Money.ZERO;
    }

    @Override
    public Money calculateFee() {
        return getBalance().isGreaterThanOrEqual(FEE_WAIVER_THRESHOLD)
                ? Money.ZERO
                : MONTHLY_MAINTENANCE_FEE;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | Overdraft Limit: " + overdraftLimit;
    }

    @Override
    protected String getStatementFooter() {
        return "Current Account | Overdraft Limit: " + overdraftLimit
                + " | Fee waived at " + FEE_WAIVER_THRESHOLD;
    }
}
