package com.bank.abstraction;

import com.bank.encapsulation.Money;

/**
 * Capability interface for account types that qualify for bank loans.
 */
public interface LoanEligible {

    Money getMaxLoanLimit();

    String applyForLoan(Money amount);
}
