package com.bank.solid.ocp;

/**
 * BEFORE (OCP Violation): Adding a new account type forces editing this conditional chain.
 */
public class InterestCalculatorOld {

    public double calculateInterest(String accountType, double balance) {
        if ("SAVINGS".equals(accountType)) {
            return balance * 0.04;
        } else if ("CURRENT".equals(accountType)) {
            return balance * 0.01;
        } else {
            throw new IllegalArgumentException("Unknown account type: " + accountType);
        }
    }
}
