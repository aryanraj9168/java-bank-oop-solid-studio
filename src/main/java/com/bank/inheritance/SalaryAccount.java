package com.bank.inheritance;

import com.bank.abstraction.LoanEligible;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.InvalidAmountException;
import com.bank.encapsulation.Money;

/**
 * Zero-minimum-balance salary account with higher interest (5.0%) and {@link LoanEligible} capability.
 *
 * <p>Demonstrates multiple interface implementation combined with multilevel class inheritance.
 */
public class SalaryAccount extends WithdrawableAccount implements LoanEligible {

    public static final double DEFAULT_INTEREST_RATE = 0.05;
    public static final double LOAN_MULTIPLIER = 5.0;

    public SalaryAccount(
            String accountId, String ownerName, String ownerEmail, Money initialBalance) {
        super(accountId, ownerName, ownerEmail, initialBalance);
    }

    @Override
    public Money getAvailableForWithdrawal() {
        return getBalance().isPositive() ? getBalance() : Money.ZERO;
    }

    @Override
    public String getAccountType() {
        return "SALARY";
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
    public Money getMaxLoanLimit() {
        return getBalance().isPositive() ? getBalance().multiply(LOAN_MULTIPLIER) : Money.ZERO;
    }

    @Override
    public String applyForLoan(Money amount) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("Loan amount must be positive");
        }
        Money maxLimit = getMaxLoanLimit();
        if (amount.isGreaterThan(maxLimit)) {
            throw new InsufficientFundsException(amount, maxLimit);
        }
        return "Loan APPROVED for " + getAccountId() + " (" + getOwnerName()
                + "): " + amount + " (Max eligible: " + maxLimit + ")";
    }

    @Override
    protected String getStatementFooter() {
        return "Salary Account | Rate: 5.0% | Loan Eligible up to " + getMaxLoanLimit();
    }
}
