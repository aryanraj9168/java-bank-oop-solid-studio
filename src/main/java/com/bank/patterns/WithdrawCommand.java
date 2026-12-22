package com.bank.patterns;

import com.bank.abstraction.AccountRepository;
import com.bank.encapsulation.AccountNotFoundException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import java.util.Objects;

/**
 * Reversible withdrawal command using auditable offsetting reversal entries on {@link #undo()}.
 */
public final class WithdrawCommand implements BankCommand {

    private final AccountRepository repository;
    private final String accountId;
    private final Money amount;
    private final String note;

    public WithdrawCommand(AccountRepository repository, String accountId, Money amount, String note) {
        this.repository = Objects.requireNonNull(repository, "Repository must not be null");
        this.accountId = Objects.requireNonNull(accountId, "Account ID must not be null");
        this.amount = Objects.requireNonNull(amount, "Amount must not be null");
        this.note = (note == null || note.isBlank()) ? "Withdrawal" : note;
    }

    @Override
    public void execute() {
        Account account = repository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        if (!(account instanceof WithdrawableAccount withdrawable)) {
            throw new IllegalStateException(
                    account.getAccountType() + " account " + accountId + " does not permit regular withdrawals");
        }
        withdrawable.withdraw(amount, note);
        repository.save(withdrawable);
    }

    @Override
    public void undo() {
        Account account = repository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.reverseDebit(amount, "Undo withdrawal: " + note);
        repository.save(account);
    }

    @Override
    public String getDescription() {
        return "Withdraw " + amount + " <- " + accountId;
    }
}
