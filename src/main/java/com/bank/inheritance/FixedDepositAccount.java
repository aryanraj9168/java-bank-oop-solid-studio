package com.bank.inheritance;

import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.TransactionType;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Fixed-term deposit account extending {@link Account} directly (NOT {@link WithdrawableAccount}).
 *
 * <p>Because it does not inherit {@code withdraw()}, early withdrawals are prevented at
 * compile time—a true Liskov Substitution Principle compliant hierarchy.
 */
public class FixedDepositAccount extends Account {

    public static final double DEFAULT_INTEREST_RATE = 0.07;

    private final int termMonths;
    private final LocalDate maturityDate;

    public FixedDepositAccount(
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            int termMonths) {
        this(accountId, ownerName, ownerEmail, initialBalance, termMonths, LocalDate.now());
    }

    public FixedDepositAccount(
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            int termMonths,
            LocalDate openDate) {
        super(accountId, ownerName, ownerEmail, initialBalance);
        if (termMonths <= 0) {
            throw new IllegalArgumentException("Term months must be positive");
        }
        Objects.requireNonNull(openDate, "Open date must not be null");
        this.termMonths = termMonths;
        this.maturityDate = openDate.plusMonths(termMonths);
    }

    public int getTermMonths() {
        return termMonths;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    /** Releases full balance only on or after {@link #maturityDate} and closes the deposit. */
    public Money withdrawAtMaturity(LocalDate currentDate) {
        Objects.requireNonNull(currentDate, "Current date must not be null");
        ensureAllowsWithdrawals();
        if (currentDate.isBefore(maturityDate)) {
            throw new AccountStateException(
                    "Fixed Deposit " + getAccountId() + " matures on " + maturityDate
                            + "; early withdrawal is prohibited");
        }
        Money payout = getBalance();
        if (payout.isPositive()) {
            debitInternal(payout, TransactionType.WITHDRAWAL, "Maturity payout");
        }
        close();
        return payout;
    }

    @Override
    public String getAccountType() {
        return "FIXED_DEPOSIT";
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
    public String getSummary() {
        return super.getSummary() + " | Matures: " + maturityDate;
    }

    @Override
    protected String getStatementFooter() {
        return "Fixed Deposit (" + termMonths + " mo) | Rate: 7.0% | Matures: " + maturityDate;
    }
}
