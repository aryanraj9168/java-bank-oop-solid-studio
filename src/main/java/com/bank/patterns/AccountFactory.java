package com.bank.patterns;

import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import java.util.Objects;

/**
 * Factory Pattern centralizing creation of all concrete {@link Account} subtypes.
 *
 * <p>Eliminates duplicated account instantiation {@code switch} blocks across CLI, GUI,
 * and repository persistence layers.
 */
public final class AccountFactory {

    public enum AccountType {
        SAVINGS("SAVINGS", "Savings Account", "SAV-"),
        CURRENT("CURRENT", "Current Account", "CUR-"),
        SALARY("SALARY", "Salary Account", "SAL-"),
        FIXED_DEPOSIT("FIXED_DEPOSIT", "Fixed Deposit Account", "FD-");

        private final String code;
        private final String displayName;
        private final String idPrefix;

        AccountType(String code, String displayName, String idPrefix) {
            this.code = code;
            this.displayName = displayName;
            this.idPrefix = idPrefix;
        }

        public String getCode() {
            return code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getIdPrefix() {
            return idPrefix;
        }

        public static AccountType fromCode(String raw) {
            Objects.requireNonNull(raw, "Account type code must not be null");
            String normalized = raw.trim().toUpperCase();
            return switch (normalized) {
                case "SAVINGS", "SAV" -> SAVINGS;
                case "CURRENT", "CUR" -> CURRENT;
                case "SALARY", "SAL" -> SALARY;
                case "FIXED_DEPOSIT", "FD" -> FIXED_DEPOSIT;
                default -> throw new IllegalArgumentException("Unknown account type: " + raw);
            };
        }
    }

    private AccountFactory() {}

    public static Account create(
            AccountType type,
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance) {
        return create(type, accountId, ownerName, ownerEmail, initialBalance, 12);
    }

    public static Account create(
            AccountType type,
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            int termMonthsIfFixedDeposit) {
        Objects.requireNonNull(type, "AccountType must not be null");
        return switch (type) {
            case SAVINGS -> new SavingsAccount(accountId, ownerName, ownerEmail, initialBalance);
            case CURRENT -> new CurrentAccount(accountId, ownerName, ownerEmail, initialBalance);
            case SALARY -> new SalaryAccount(accountId, ownerName, ownerEmail, initialBalance);
            case FIXED_DEPOSIT -> new FixedDepositAccount(
                    accountId, ownerName, ownerEmail, initialBalance, termMonthsIfFixedDeposit);
        };
    }

    public static Account createFromCode(
            String typeCode,
            String accountId,
            String ownerName,
            String ownerEmail,
            Money initialBalance,
            int termMonthsIfFixedDeposit) {
        return create(
                AccountType.fromCode(typeCode),
                accountId,
                ownerName,
                ownerEmail,
                initialBalance,
                termMonthsIfFixedDeposit);
    }
}
