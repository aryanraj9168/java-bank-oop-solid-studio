package com.bank.solid.lsp;

import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.Money;

/**
 * BEFORE (LSP Violation - Banking Example): Claims to implement {@link Withdrawable}
 * but throws {@link UnsupportedOperationException} at runtime.
 */
public class BrokenFixedDepositAccount implements Withdrawable {

    private final String accountId;
    private final Money balance;

    public BrokenFixedDepositAccount(String accountId, Money balance) {
        this.accountId = accountId;
        this.balance = balance;
    }

    @Override
    public void withdraw(Money amount) {
        throw new UnsupportedOperationException(
                "Fixed Deposit " + accountId + " cannot be withdrawn early");
    }

    public String getAccountId() {
        return accountId;
    }

    public Money getBalance() {
        return balance;
    }
}
