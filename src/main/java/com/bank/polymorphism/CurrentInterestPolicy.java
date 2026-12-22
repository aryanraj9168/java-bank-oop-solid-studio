package com.bank.polymorphism;

import com.bank.abstraction.InterestPolicy;
import com.bank.encapsulation.Money;

/**
 * Concrete {@link InterestPolicy} applying 1.0% interest to positive current account balances.
 */
public class CurrentInterestPolicy implements InterestPolicy {

    @Override
    public Money calculate(Money balance) {
        return balance.isPositive() ? balance.multiply(0.01) : Money.ZERO;
    }

    @Override
    public String describe() {
        return "Current Policy (1.0%)";
    }
}
