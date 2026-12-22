package com.bank.encapsulation;

/**
 * Rich enum categorizing account ledger entries with credit/debit semantics.
 */
public enum TransactionType {

    DEPOSIT("Deposit", true),
    WITHDRAWAL("Withdrawal", false),
    TRANSFER_IN("Transfer In", true),
    TRANSFER_OUT("Transfer Out", false),
    INTEREST("Interest Credit", true),
    FEE("Monthly Fee", false),
    REVERSAL_CREDIT("Reversal Credit", true),
    REVERSAL_DEBIT("Reversal Debit", false);

    private final String label;
    private final boolean credit;

    TransactionType(String label, boolean credit) {
        this.label = label;
        this.credit = credit;
    }

    public String getLabel() {
        return label;
    }

    public boolean isCredit() {
        return credit;
    }

    public String getSign() {
        return credit ? "+" : "-";
    }
}
