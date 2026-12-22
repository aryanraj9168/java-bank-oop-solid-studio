package com.bank.polymorphism;

import com.bank.abstraction.InterestPolicy;
import com.bank.encapsulation.Money;

/**
 * Concrete {@link InterestPolicy} applying 4.0% interest to savings balances.
 */
public class SavingsInterestPolicy implements InterestPolicy {

    @Override
    public Money calculate(Money balance) {
        return balance.isPositive() ? balance.multiply(0.04) : Money.ZERO;
    }

    @Override
    public String describe() {
        return "Savings Policy (4.0%)";
    }
}
