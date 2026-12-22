package com.bank.encapsulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Standalone demonstration of strong Encapsulation in Java OOP.
 *
 * <p>Key guarantees:
 * <ul>
 *   <li>All fields are {@code private}; identity fields are {@code final}.</li>
 *   <li>Balance can only change through validated {@link #deposit(Money)} and {@link #withdraw(Money)}.</li>
 *   <li>State transitions ({@link #freeze()}, {@link #activate()}, {@link #close()}) enforce invariants.</li>
 *   <li>{@link #getTransactions()} returns an unmodifiable defensive copy so callers cannot tamper with history.</li>
 * </ul>
 */
public class EncapsulatedAccount {

    private final String accountId;
    private final String ownerEmail;
    private Money balance;
    private AccountStatus status;
    private final List<Transaction> transactions;

    public EncapsulatedAccount(String accountId, String ownerEmail, Money initialBalance) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Account ID must not be blank");
        }
        if (ownerEmail == null || !ownerEmail.contains("@")) {
            throw new IllegalArgumentException("Valid owner email is required");
        }
        Objects.requireNonNull(initialBalance, "Initial balance must not be null");
        if (initialBalance.isNegative()) {
            throw new InvalidAmountException("Initial balance cannot be negative: " + initialBalance);
        }

        this.accountId = accountId.trim();
        this.ownerEmail = ownerEmail.trim();
        this.balance = initialBalance;
        this.status = AccountStatus.ACTIVE;
        this.transactions = new ArrayList<>();
    }

    public void deposit(Money amount) {
        if (!status.allowsDeposits()) {
            throw new AccountStateException("Cannot deposit into a " + status.getLabel() + " account");
        }
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("Deposit amount must be positive");
        }
        balance = balance.add(amount);
        transactions.add(Transaction.create(TransactionType.DEPOSIT, amount, balance, "Direct deposit"));
    }

    public void withdraw(Money amount) {
        if (!status.allowsWithdrawals()) {
            throw new AccountStateException("Cannot withdraw from a " + status.getLabel() + " account");
        }
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException("Withdrawal amount must be positive");
        }
        if (amount.isGreaterThan(balance)) {
            throw new InsufficientFundsException(amount, balance);
        }
        balance = balance.subtract(amount);
        transactions.add(Transaction.create(TransactionType.WITHDRAWAL, amount, balance, "Direct withdrawal"));
    }

    public void freeze() {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Cannot freeze a closed account");
        }
        status = AccountStatus.FROZEN;
    }

    public void activate() {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Cannot reactivate a closed account");
        }
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (!balance.isZero()) {
            throw new AccountStateException(
                    "Account balance must be $0.00 before closing (current: " + balance + ")");
        }
        status = AccountStatus.CLOSED;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public Money getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    /** Returns an unmodifiable defensive copy to protect internal ledger integrity. */
    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof EncapsulatedAccount other)) {
            return false;
        }
        return accountId.equals(other.accountId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId);
    }

    @Override
    public String toString() {
        return "EncapsulatedAccount{id='" + accountId
                + "', owner='" + ownerEmail
                + "', balance=" + balance
                + ", status=" + status.getLabel() + "}";
    }
}
