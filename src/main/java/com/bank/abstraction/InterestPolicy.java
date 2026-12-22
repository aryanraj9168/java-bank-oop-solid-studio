package com.bank.abstraction;

import com.bank.encapsulation.Money;
import java.util.Objects;

/**
 * Strategy interface for calculating interest on an account balance.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>{@code @FunctionalInterface}: supports both concrete classes and Java lambdas.</li>
 *   <li>{@code default} method: {@link #describe()}.</li>
 *   <li>{@code static} factory method: {@link #fixedRate(String, double)}.</li>
 * </ul>
 */
@FunctionalInterface
public interface InterestPolicy {

    Money calculate(Money balance);

    default String describe() {
        return getClass().getSimpleName();
    }

    static InterestPolicy fixedRate(String policyName, double annualRate) {
        Objects.requireNonNull(policyName, "Policy name must not be null");
        if (annualRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        return new InterestPolicy() {
            @Override
            public Money calculate(Money balance) {
                return balance.multiply(annualRate);
            }

            @Override
            public String describe() {
                return policyName + " (" + String.format("%.1f%%", annualRate * 100) + ")";
            }
        };
    }
}
