package com.bank.polymorphism;

import com.bank.abstraction.InterestPolicy;
import com.bank.encapsulation.Money;

/**
 * Concrete {@link InterestPolicy} applying 5.0% interest to salary balances.
 */
public class SalaryInterestPolicy implements InterestPolicy {

    @Override
    public Money calculate(Money balance) {
        return balance.isPositive() ? balance.multiply(0.05) : Money.ZERO;
    }

    @Override
    public String describe() {
        return "Salary Policy (5.0%)";
    }
}
