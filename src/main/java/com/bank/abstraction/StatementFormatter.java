package com.bank.abstraction;

import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.Transaction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Formats bank account statements using a {@code static} nested Builder class.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Static nested class ({@link Builder}) with fluent method chaining.</li>
 *   <li>Single Responsibility: formatting logic isolated from account business rules.</li>
 * </ul>
 */
public final class StatementFormatter {

    private static final DateTimeFormatter HEADER_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String accountId;
    private final String accountType;
    private final String ownerName;
    private final String ownerEmail;
    private final AccountStatus status;
    private final Money balance;
    private final List<Transaction> transactions;
    private final String footerNote;

    private StatementFormatter(Builder builder) {
        this.accountId = builder.accountId;
        this.accountType = builder.accountType;
        this.ownerName = builder.ownerName;
        this.ownerEmail = builder.ownerEmail;
        this.status = builder.status;
        this.balance = builder.balance;
        this.transactions = List.copyOf(builder.transactions);
        this.footerNote = builder.footerNote;
    }

    public static Builder builder(String accountId, String accountType) {
        return new Builder(accountId, accountType);
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        sb.append("+--------------------------------------------------------------+\n");
        sb.append(String.format("| BANK STATEMENT  (%s)%n", accountType));
        sb.append("+--------------------------------------------------------------+\n");
        sb.append("  Account ID : ").append(accountId).append("\n");
        if (ownerName != null && !ownerName.isBlank()) {
            sb.append("  Owner      : ").append(ownerName).append("\n");
        }
        sb.append("  Email      : ").append(ownerEmail).append("\n");
        sb.append("  Status     : ").append(status.getLabel()).append("\n");
        sb.append("  Balance    : ").append(balance).append("\n");
        sb.append("  Generated  : ").append(LocalDateTime.now().format(HEADER_TIME)).append("\n");
        sb.append("  ------------------------------------------------------------\n");
        if (transactions.isEmpty()) {
            sb.append("  No transactions recorded.\n");
        } else {
            sb.append("  Transactions (").append(transactions.size()).append("):\n");
            for (Transaction txn : transactions) {
                sb.append("    ").append(txn.formatLine()).append("\n");
            }
        }
        if (footerNote != null && !footerNote.isBlank()) {
            sb.append("  Note: ").append(footerNote).append("\n");
        }
        sb.append("+--------------------------------------------------------------+");
        return sb.toString();
    }

    /** Static nested Builder class for fluent statement construction. */
    public static final class Builder {

        private final String accountId;
        private final String accountType;
        private String ownerName = "";
        private String ownerEmail = "";
        private AccountStatus status = AccountStatus.ACTIVE;
        private Money balance = Money.ZERO;
        private List<Transaction> transactions = new ArrayList<>();
        private String footerNote = "";

        private Builder(String accountId, String accountType) {
            this.accountId = accountId;
            this.accountType = accountType;
        }

        public Builder ownerName(String ownerName) {
            this.ownerName = ownerName;
            return this;
        }

        public Builder ownerEmail(String ownerEmail) {
            this.ownerEmail = ownerEmail;
            return this;
        }

        public Builder status(AccountStatus status) {
            this.status = status;
            return this;
        }

        public Builder balance(Money balance) {
            this.balance = balance;
            return this;
        }

        public Builder transactions(List<Transaction> transactions) {
            this.transactions = new ArrayList<>(transactions);
            return this;
        }

        public Builder footerNote(String footerNote) {
            this.footerNote = footerNote;
            return this;
        }

        public StatementFormatter build() {
            return new StatementFormatter(this);
        }
    }
}
