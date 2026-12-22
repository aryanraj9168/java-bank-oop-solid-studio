package com.bank.encapsulation;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Immutable ledger entry modeled as a Java {@code record}.
 *
 * <p>Demonstrates compact constructor validation, automatic {@code equals}/{@code hashCode},
 * and a thread-safe {@code static} sequence generator.
 */
public record Transaction(
        String transactionId,
        TransactionType type,
        Money amount,
        Money balanceAfter,
        String description,
        Instant timestamp) {

    private static final AtomicLong SEQUENCE = new AtomicLong(1000);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    public Transaction {
        Objects.requireNonNull(transactionId, "Transaction ID must not be null");
        Objects.requireNonNull(type, "Transaction type must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");
        Objects.requireNonNull(balanceAfter, "Balance after must not be null");
        Objects.requireNonNull(description, "Description must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        if (!amount.isPositive()) {
            throw new InvalidAmountException("Transaction amount must be positive: " + amount);
        }
    }

    public static Transaction create(
            TransactionType type, Money amount, Money balanceAfter, String description) {
        String id = "TXN-" + SEQUENCE.incrementAndGet();
        return new Transaction(id, type, amount, balanceAfter, description, Instant.now());
    }

    public String formatLine() {
        return String.format(
                "[%s] %-10s | %-15s | %s%-10s | Balance: %-10s | %s",
                FORMATTER.format(timestamp),
                transactionId,
                type.getLabel(),
                type.getSign(),
                amount,
                balanceAfter,
                description);
    }
}
