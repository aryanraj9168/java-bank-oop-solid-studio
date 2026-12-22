package com.bank.polymorphism;

import com.bank.abstraction.InterestPolicy;
import com.bank.encapsulation.Money;

/**
 * Concrete {@link InterestPolicy} applying 7.0% interest to fixed-deposit balances.
 */
public class FixedDepositInterestPolicy implements InterestPolicy {

    @Override
    public Money calculate(Money balance) {
        return balance.isPositive() ? balance.multiply(0.07) : Money.ZERO;
    }

    @Override
    public String describe() {
        return "Fixed Deposit Policy (7.0%)";
    }
}
