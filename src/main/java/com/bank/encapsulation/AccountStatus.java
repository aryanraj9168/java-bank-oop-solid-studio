package com.bank.encapsulation;

/**
 * Rich enum representing lifecycle states of a bank account.
 *
 * <p>Demonstrates OOP enums carrying fields and domain behavior.
 */
public enum AccountStatus {

    ACTIVE("Active", true, true),
    FROZEN("Frozen", true, false),
    CLOSED("Closed", false, false);

    private final String label;
    private final boolean allowsDeposits;
    private final boolean allowsWithdrawals;

    AccountStatus(String label, boolean allowsDeposits, boolean allowsWithdrawals) {
        this.label = label;
        this.allowsDeposits = allowsDeposits;
        this.allowsWithdrawals = allowsWithdrawals;
    }

    public String getLabel() {
        return label;
    }

    public boolean allowsDeposits() {
        return allowsDeposits;
    }

    public boolean allowsWithdrawals() {
        return allowsWithdrawals;
    }

    public boolean canTransact() {
        return allowsDeposits && allowsWithdrawals;
    }
}
