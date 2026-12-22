package com.bank.inheritance;

import com.bank.abstraction.Depositable;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.StatementFormatter;
import com.bank.abstraction.StatementProvider;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.InvalidAmountException;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.Transaction;
import com.bank.encapsulation.TransactionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Abstract base class for all Bank accounts.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li><b>Abstraction</b>: abstract class combining shared state with abstract hooks.</li>
 *   <li><b>Template Method Pattern</b>: {@code final} methods {@link #deposit(Money, String)} and
 *       {@link #applyPeriodicCycle()} enforce invariants while delegating type-specific rules to subclasses.</li>
 *   <li><b>Access Modifiers</b>: {@code private} fields, {@code protected} subclass hooks,
 *       package-private {@link #receiveTransfer(Money, String, String)}, and {@code public} API.</li>
 *   <li><b>Static State</b>: tracks total accounts created across the bank.</li>
 * </ul>
 */
public abstract class Account implements Depositable, StatementProvider {

    private static final AtomicInteger TOTAL_ACCOUNTS_CREATED = new AtomicInteger(0);

    private final String accountId;
    private final String ownerName;
    private final String ownerEmail;
    private Money balance;
    private AccountStatus status;
    private final List<Transaction> transactions;

    protected Account(String accountId, String ownerName, String ownerEmail, Money initialBalance) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Account ID must not be blank");
        }
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Owner name must not be blank");
        }
        if (ownerEmail == null || !ownerEmail.contains("@")) {
            throw new IllegalArgumentException("Valid owner email is required");
        }
        Objects.requireNonNull(initialBalance, "Initial balance must not be null");
        if (initialBalance.isNegative()) {
            throw new InvalidAmountException("Initial balance cannot be negative: " + initialBalance);
        }

        this.accountId = accountId.trim();
        this.ownerName = ownerName.trim();
        this.ownerEmail = ownerEmail.trim();
        this.balance = initialBalance;
        this.status = AccountStatus.ACTIVE;
        this.transactions = new ArrayList<>();
        TOTAL_ACCOUNTS_CREATED.incrementAndGet();
    }

    public static int getTotalAccountsCreated() {
        return TOTAL_ACCOUNTS_CREATED.get();
    }

    /** Compile-time overloaded deposit with default description. */
    @Override
    public final void deposit(Money amount) {
        deposit(amount, "Standard deposit");
    }

    /** Final template method ensuring all deposits validate status, amount, and record a ledger entry. */
    public final void deposit(Money amount, String description) {
        ensureAllowsDeposits();
        requirePositiveAmount(amount, "Deposit amount must be positive");
        String note = (description == null || description.isBlank()) ? "Standard deposit" : description;
        creditInternal(amount, TransactionType.DEPOSIT, note);
    }

    /** Applies an injected {@link InterestPolicy} (Strategy pattern / OCP). */
    public final Money applyInterestPolicy(InterestPolicy policy) {
        Objects.requireNonNull(policy, "InterestPolicy must not be null");
        ensureAllowsDeposits();
        Money interest = policy.calculate(balance);
        if (interest.isPositive()) {
            creditInternal(interest, TransactionType.INTEREST, "Interest via " + policy.describe());
        }
        return interest;
    }

    /**
     * Final Template Method executing a full periodic interest &amp; fee cycle.
     * Subclasses customize {@link #calculateInterest()} and {@link #calculateFee()}.
     */
    public final void applyPeriodicCycle() {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Cannot run periodic cycle on closed account " + accountId);
        }
        Money interest = calculateInterest();
        if (interest.isPositive()) {
            creditInternal(interest, TransactionType.INTEREST, getAccountType() + " periodic interest");
        }
        Money fee = calculateFee();
        if (fee.isPositive()) {
            debitInternal(fee, TransactionType.FEE, getAccountType() + " maintenance fee");
        }
    }

    /** Package-private method used by {@link WithdrawableAccount#transferTo} to record TRANSFER_IN. */
    void receiveTransfer(Money amount, String fromAccountId, String note) {
        ensureAllowsDeposits();
        requirePositiveAmount(amount, "Transfer amount must be positive");
        String desc = "From " + fromAccountId + (note == null || note.isBlank() ? "" : ": " + note);
        creditInternal(amount, TransactionType.TRANSFER_IN, desc);
    }

    /** Offsetting debit used by Command Pattern Undo/Redo to keep the ledger immutable and auditable. */
    public final void reverseCredit(Money amount, String reason) {
        requirePositiveAmount(amount, "Reversal amount must be positive");
        String desc = (reason == null || reason.isBlank()) ? "Reversed credit" : reason;
        debitInternal(amount, TransactionType.REVERSAL_DEBIT, desc);
    }

    /** Offsetting credit used by Command Pattern Undo/Redo to keep the ledger immutable and auditable. */
    public final void reverseDebit(Money amount, String reason) {
        requirePositiveAmount(amount, "Reversal amount must be positive");
        String desc = (reason == null || reason.isBlank()) ? "Reversed debit" : reason;
        creditInternal(amount, TransactionType.REVERSAL_CREDIT, desc);
    }

    /** Restores persisted transaction history when loading accounts from storage. */
    public final void restoreTransactions(List<Transaction> historicalTransactions) {
        Objects.requireNonNull(historicalTransactions, "Historical transactions must not be null");
        transactions.clear();
        transactions.addAll(historicalTransactions);
    }

    protected final void creditInternal(Money amount, TransactionType type, String description) {
        balance = balance.add(amount);
        transactions.add(Transaction.create(type, amount, balance, description));
    }

    protected final void debitInternal(Money amount, TransactionType type, String description) {
        balance = balance.subtract(amount);
        transactions.add(Transaction.create(type, amount, balance, description));
    }

    protected final void ensureAllowsDeposits() {
        if (!status.allowsDeposits()) {
            throw new AccountStateException(
                    "Deposits are not allowed on " + status.getLabel() + " account " + accountId);
        }
    }

    protected final void ensureAllowsWithdrawals() {
        if (!status.allowsWithdrawals()) {
            throw new AccountStateException(
                    "Withdrawals are not allowed on " + status.getLabel() + " account " + accountId);
        }
    }

    protected final void requirePositiveAmount(Money amount, String message) {
        if (amount == null || !amount.isPositive()) {
            throw new InvalidAmountException(message);
        }
    }

    public void freeze() {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Cannot freeze closed account " + accountId);
        }
        status = AccountStatus.FROZEN;
    }

    public void activate() {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Cannot reactivate closed account " + accountId);
        }
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (!balance.isZero()) {
            throw new AccountStateException(
                    "Cannot close account " + accountId + " with non-zero balance " + balance);
        }
        status = AccountStatus.CLOSED;
    }

    public abstract String getAccountType();

    public abstract Money calculateInterest();

    public abstract Money calculateFee();

    public String getSummary() {
        return String.format(
                "[%-13s] %-8s | %-15s | Balance: %-10s | Status: %s",
                getAccountType(), accountId, ownerName, balance, status.getLabel());
    }

    @Override
    public String generateStatement() {
        return StatementFormatter.builder(accountId, getAccountType())
                .ownerName(ownerName)
                .ownerEmail(ownerEmail)
                .status(status)
                .balance(balance)
                .transactions(transactions)
                .footerNote(getStatementFooter())
                .build()
                .format();
    }

    protected String getStatementFooter() {
        return "Bank - Member FDIC";
    }

    public String getAccountId() {
        return accountId;
    }

    public String getOwnerName() {
        return ownerName;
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

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Account other)) {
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
        return getSummary();
    }
}
