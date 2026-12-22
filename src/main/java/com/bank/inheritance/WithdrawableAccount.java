package com.bank.inheritance;

import com.bank.abstraction.Depositable;
import com.bank.abstraction.Transferable;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.TransactionType;
import java.util.Objects;

/**
 * Intermediate abstract tier for accounts that permit withdrawals and outbound transfers.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li><b>Multilevel Inheritance</b>: {@code Account -> WithdrawableAccount -> Savings/Current/SalaryAccount}.</li>
 *   <li><b>Compiler-Enforced LSP</b>: non-withdrawable accounts like {@link FixedDepositAccount}
 *       extend {@link Account} directly and never inherit {@code withdraw()}.</li>
 * </ul>
 */
public abstract class WithdrawableAccount extends Account implements Withdrawable, Transferable {

    protected WithdrawableAccount(
            String accountId, String ownerName, String ownerEmail, Money initialBalance) {
        super(accountId, ownerName, ownerEmail, initialBalance);
    }

    @Override
    public final void withdraw(Money amount) {
        withdraw(amount, "Standard withdrawal");
    }

    /** Final template method enforcing withdrawal status, positive amount, and subtype-specific limit. */
    public final void withdraw(Money amount, String description) {
        ensureAllowsWithdrawals();
        requirePositiveAmount(amount, "Withdrawal amount must be positive");
        Money available = getAvailableForWithdrawal();
        if (amount.isGreaterThan(available)) {
            throw new InsufficientFundsException(amount, available);
        }
        String note = (description == null || description.isBlank()) ? "Standard withdrawal" : description;
        debitInternal(amount, TransactionType.WITHDRAWAL, note);
    }

    @Override
    public void transferTo(Depositable target, Money amount, String note) {
        Objects.requireNonNull(target, "Transfer target must not be null");
        if (target == this) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        ensureAllowsWithdrawals();
        requirePositiveAmount(amount, "Transfer amount must be positive");
        Money available = getAvailableForWithdrawal();
        if (amount.isGreaterThan(available)) {
            throw new InsufficientFundsException(amount, available);
        }

        if (target instanceof Account targetAccount) {
            String targetId = targetAccount.getAccountId();
            String outDesc = "To " + targetId + (note == null || note.isBlank() ? "" : ": " + note);
            debitInternal(amount, TransactionType.TRANSFER_OUT, outDesc);
            targetAccount.receiveTransfer(amount, getAccountId(), note);
        } else {
            debitInternal(amount, TransactionType.TRANSFER_OUT, note == null ? "External transfer" : note);
            target.deposit(amount);
        }
    }

    /** Subclass hook returning maximum withdrawable amount (accounting for min balance or overdraft). */
    public abstract Money getAvailableForWithdrawal();
}
