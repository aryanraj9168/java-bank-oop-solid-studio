package com.bank.abstraction;

import com.bank.encapsulation.Money;
import java.time.Instant;

/**
 * Sealed domain event hierarchy showcasing Java 21 {@code sealed} interfaces,
 * {@code record} subtypes, and exhaustive {@code switch} pattern matching.
 */
public sealed interface AccountEvent
        permits AccountEvent.DepositEvent,
                AccountEvent.WithdrawalEvent,
                AccountEvent.TransferEvent,
                AccountEvent.InterestEvent {

    String accountId();

    Money amount();

    Instant occurredAt();

    record DepositEvent(String accountId, Money amount, Instant occurredAt)
            implements AccountEvent {}

    record WithdrawalEvent(String accountId, Money amount, Instant occurredAt)
            implements AccountEvent {}

    record TransferEvent(String accountId, String targetAccountId, Money amount, Instant occurredAt)
            implements AccountEvent {}

    record InterestEvent(String accountId, Money amount, String policyName, Instant occurredAt)
            implements AccountEvent {}

    /** Exhaustive pattern-matching switch (no default branch needed because the hierarchy is sealed). */
    static String describe(AccountEvent event) {
        return switch (event) {
            case DepositEvent e ->
                    "Deposited " + e.amount() + " into " + e.accountId();
            case WithdrawalEvent e ->
                    "Withdrew " + e.amount() + " from " + e.accountId();
            case TransferEvent e ->
                    "Transferred " + e.amount() + " from " + e.accountId() + " to " + e.targetAccountId();
            case InterestEvent e ->
                    "Credited " + e.amount() + " interest to " + e.accountId() + " via " + e.policyName();
        };
    }
}
